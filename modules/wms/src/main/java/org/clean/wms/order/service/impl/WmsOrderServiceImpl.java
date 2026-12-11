package org.clean.wms.order.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.wms.address.entity.WmsAddress;
import org.clean.wms.address.mapper.WmsAddressMapper;
import org.clean.wms.order.dto.WmsOrderCreateDTO;
import org.clean.wms.order.service.WmsOrderService;
import org.clean.wms.order.vo.WmsOrderProductVO;
import org.clean.wms.order.vo.WmsOrderStatsVO;
import org.clean.wms.order.vo.WmsOrderVO;
import org.clean.wms.sale.dto.WmsSaleItemDTO;
import org.clean.wms.sale.dto.WmsSaleSaveDTO;
import org.clean.wms.sale.entity.WmsSale;
import org.clean.wms.sale.entity.WmsSaleDetail;
import org.clean.wms.sale.mapper.WmsSaleDetailMapper;
import org.clean.wms.sale.mapper.WmsSaleMapper;
import org.clean.wms.sale.service.WmsSaleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.clean.wms.product.entity.table.WmsProductTableDef.WMS_PRODUCT;
import static org.clean.wms.sale.entity.table.WmsSaleTableDef.WMS_SALE;
import static org.clean.wms.sale.entity.table.WmsSaleDetailTableDef.WMS_SALE_DETAIL;

@Service
@RequiredArgsConstructor
public class WmsOrderServiceImpl implements WmsOrderService {

    private final WmsSaleMapper saleMapper;
    private final WmsSaleDetailMapper saleDetailMapper;
    private final WmsAddressMapper addressMapper;
    private final WmsSaleService saleService;

    @Override
    public Page<WmsOrderVO> page(Long userId, Page<WmsOrderVO> page, Integer status) {
        QueryWrapper qw = QueryWrapper.create()
                .select(WMS_SALE.ALL_COLUMNS)
                .from(WMS_SALE)
                .where(WMS_SALE.CUSTOMER_ID.eq(userId));

        if (status != null) {
            qw.and(WMS_SALE.STATUS.eq(status));
        }

        qw.orderBy(WMS_SALE.CREATE_TIME.desc());
        Page<WmsSale> salePage = saleMapper.paginate(page.getPageNumber(), page.getPageSize(), qw);

        Page<WmsOrderVO> result = new Page<>();
        result.setPageNumber(salePage.getPageNumber());
        result.setPageSize(salePage.getPageSize());
        result.setTotalRow(salePage.getTotalRow());
        result.setTotalPage(salePage.getTotalPage());
        result.setRecords(convertToVO(salePage.getRecords()));

        return result;
    }

    @Override
    public Page<WmsOrderVO> adminPage(Page<WmsOrderVO> page, Integer status) {
        QueryWrapper qw = QueryWrapper.create()
                .select(WMS_SALE.ALL_COLUMNS)
                .from(WMS_SALE)
                .where(WMS_SALE.ID.isNotNull());

        if (status != null) {
            qw.and(WMS_SALE.STATUS.eq(status));
        }

        qw.orderBy(WMS_SALE.CREATE_TIME.desc());
        Page<WmsSale> salePage = saleMapper.paginate(page.getPageNumber(), page.getPageSize(), qw);

        Page<WmsOrderVO> result = new Page<>();
        result.setPageNumber(salePage.getPageNumber());
        result.setPageSize(salePage.getPageSize());
        result.setTotalRow(salePage.getTotalRow());
        result.setTotalPage(salePage.getTotalPage());
        result.setRecords(convertToVO(salePage.getRecords()));

        return result;
    }

    @Override
    public WmsOrderVO getById(Long userId, Long id) {
        WmsSale sale = saleMapper.selectOneById(id);
        if (sale == null) {
            return null;
        }
        if (userId != null && !userId.equals(sale.getCustomerId())) {
            return null;
        }

        WmsOrderVO vo = convertToVO(sale);

        QueryWrapper detailQw = QueryWrapper.create()
                .select(
                        WMS_SALE_DETAIL.ALL_COLUMNS,
                        WMS_PRODUCT.NAME.as("productName"),
                        WMS_PRODUCT.IMAGE_URL.as("productImage"),
                        WMS_PRODUCT.SPEC.as("productSpec")
                )
                .from(WMS_SALE_DETAIL)
                .leftJoin(WMS_PRODUCT).on(WMS_SALE_DETAIL.PRODUCT_ID.eq(WMS_PRODUCT.ID))
                .where(WMS_SALE_DETAIL.SALE_ID.eq(id));
        List<WmsOrderProductVO> detailList = saleDetailMapper.selectListByQueryAs(detailQw, WmsOrderProductVO.class);

        List<WmsOrderVO.OrderProduct> products = new ArrayList<>();
        for (WmsOrderProductVO detail : detailList) {
            WmsOrderVO.OrderProduct product = new WmsOrderVO.OrderProduct();
            product.setProductId(detail.getProductId());
            product.setProductName(detail.getProductName());
            product.setProductImage(detail.getProductImage());
            product.setProductSpec(detail.getProductSpec());
            product.setPrice(detail.getPrice());
            product.setQuantity(detail.getQuantity() != null ? detail.getQuantity().intValue() : 0);
            products.add(product);
        }
        vo.setProducts(products);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WmsOrderVO create(Long userId, WmsOrderCreateDTO dto) {
        WmsAddress address = addressMapper.selectOneById(dto.getAddressId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("收货地址不存在");
        }

        WmsSale sale = new WmsSale();
        sale.setOrderNo(generateOrderNo());
        sale.setCustomerId(userId);
        sale.setCustomerName(address.getName());
        sale.setCustomerPhone(address.getPhone());
        sale.setCustomerAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetail());
        sale.setOrderDate(LocalDate.now());
        sale.setStatus(0);
        sale.setTotalAmount(dto.getTotalAmount() != null ? dto.getTotalAmount() : BigDecimal.ZERO);
        sale.setDiscountAmount(BigDecimal.ZERO);
        sale.setPaidAmount(BigDecimal.ZERO);
        sale.setCreateTime(LocalDateTime.now());

        saleMapper.insert(sale);

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<WmsSaleDetail> details = new ArrayList<>();
        for (WmsOrderCreateDTO.OrderProduct product : dto.getProducts()) {
            WmsSaleDetail detail = new WmsSaleDetail();
            detail.setSaleId(sale.getId());
            detail.setProductId(product.getProductId());
            detail.setPrice(product.getPrice());
            detail.setQuantity(new BigDecimal(product.getQuantity()));
            detail.setAmount(product.getPrice().multiply(new BigDecimal(product.getQuantity())));
            detail.setShippedQuantity(BigDecimal.ZERO);
            detail.setTaxRate(BigDecimal.ZERO);
            detail.setTaxAmount(BigDecimal.ZERO);
            details.add(detail);
            saleDetailMapper.insert(detail);
            totalAmount = totalAmount.add(detail.getAmount());
        }

        sale.setTotalAmount(totalAmount);
        saleMapper.update(sale);

        return convertToVO(sale);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long id) {
        saleService.approve(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void complete(Long id) {
        saleService.ship(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long userId, Long id) {
        WmsSale sale = saleMapper.selectOneById(id);
        if (sale == null) {
            throw new RuntimeException("订单不存在");
        }
        if (userId != null && !userId.equals(sale.getCustomerId())) {
            throw new RuntimeException("无权操作此订单");
        }

        saleService.cancel(id);
    }

    private List<WmsOrderVO> convertToVO(List<WmsSale> sales) {
        List<WmsOrderVO> result = new ArrayList<>();
        for (WmsSale sale : sales) {
            result.add(convertToVO(sale));
        }
        return result;
    }

    private WmsOrderVO convertToVO(WmsSale sale) {
        WmsOrderVO vo = new WmsOrderVO();
        vo.setId(sale.getId());
        vo.setOrderNo(sale.getOrderNo());
        vo.setCustomerName(sale.getCustomerName());
        vo.setCustomerPhone(sale.getCustomerPhone());
        vo.setCustomerAddress(sale.getCustomerAddress());
        vo.setTotalAmount(sale.getTotalAmount());
        vo.setStatus(sale.getStatus());
        vo.setStatusText(getStatusText(sale.getStatus()));
        vo.setCreateTime(sale.getCreateTime());
        return vo;
    }

    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case 0 -> "待确认";
            case 1 -> "已确认";
            case 2 -> "已完成";
            case 3 -> "已取消";
            default -> "未知";
        };
    }

    private String generateOrderNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String seq = String.format("%04d", (int) (System.currentTimeMillis() % 10000));
        return "MO" + date + seq;
    }

    @Override
    public WmsOrderStatsVO getStats() {
        WmsOrderStatsVO stats = new WmsOrderStatsVO();

        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime todayEnd = today.plusDays(1).atStartOfDay();

        QueryWrapper todayQw = QueryWrapper.create()
                .from(WMS_SALE)
                .where(WMS_SALE.CREATE_TIME.ge(todayStart))
                .and(WMS_SALE.CREATE_TIME.lt(todayEnd));
        long todayOrders = saleMapper.selectCountByQuery(todayQw);
        stats.setTodayOrders((int) todayOrders);

        QueryWrapper pendingQw = QueryWrapper.create()
                .from(WMS_SALE)
                .where(WMS_SALE.STATUS.eq(0));
        long pendingOrders = saleMapper.selectCountByQuery(pendingQw);
        stats.setPendingOrders((int) pendingOrders);

        stats.setLowStock(0);

        return stats;
    }
}
