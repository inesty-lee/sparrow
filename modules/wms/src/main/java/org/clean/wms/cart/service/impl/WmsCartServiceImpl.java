package org.clean.wms.cart.service.impl;

import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.common.secure.AuthContextHolder;
import org.clean.wms.cart.dto.WmsCartAddDTO;
import org.clean.wms.cart.dto.WmsCartUpdateDTO;
import org.clean.wms.cart.entity.WmsCart;
import org.clean.wms.cart.mapper.WmsCartMapper;
import org.clean.wms.cart.service.WmsCartService;
import org.clean.wms.cart.vo.WmsCartVO;
import org.clean.wms.product.entity.WmsProduct;
import org.clean.wms.product.mapper.WmsProductMapper;
import org.clean.wms.stock.entity.WmsStock;
import org.clean.wms.stock.mapper.WmsStockMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.clean.wms.cart.entity.table.WmsCartTableDef.WMS_CART;
import static org.clean.wms.product.entity.table.WmsProductTableDef.WMS_PRODUCT;
import static org.clean.wms.stock.entity.table.WmsStockTableDef.WMS_STOCK;

@Service
@RequiredArgsConstructor
public class WmsCartServiceImpl implements WmsCartService {

    private final WmsCartMapper cartMapper;
    private final WmsProductMapper productMapper;
    private final WmsStockMapper stockMapper;

    @Override
    public List<WmsCartVO> list(Long userId) {
        QueryWrapper qw = QueryWrapper.create()
                .select(
                        WMS_CART.ALL_COLUMNS,
                        WMS_PRODUCT.NAME.as("productName"),
                        WMS_PRODUCT.PID.as("productPid"),
                        WMS_PRODUCT.IMAGE_URL.as("productImage"),
                        WMS_PRODUCT.IMAGES.as("productImages"),
                        WMS_PRODUCT.CODE.as("productCode")
                )
                .from(WMS_CART)
                .leftJoin(WMS_PRODUCT).on(WMS_CART.PRODUCT_ID.eq(WMS_PRODUCT.ID))
                .where(WMS_CART.USER_ID.eq(userId))
                .orderBy(WMS_CART.CREATE_TIME.desc());

        List<WmsCartVO> cartList = cartMapper.selectListByQueryAs(qw, WmsCartVO.class);

        for (WmsCartVO cart : cartList) {
            cart.setSubtotal(cart.getPrice().multiply(new BigDecimal(cart.getQuantity())));
            
            QueryWrapper stockQw = QueryWrapper.create()
                    .where(WMS_STOCK.PRODUCT_ID.eq(cart.getProductId()));
            List<WmsStock> stocks = stockMapper.selectListByQuery(stockQw);
            int totalStock = stocks.stream().mapToInt(s -> s.getQuantity().intValue()).sum();
            cart.setStock(totalStock);
        }

        return cartList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(Long userId, WmsCartAddDTO dto) {
        QueryWrapper qw = QueryWrapper.create()
                .where(WMS_CART.USER_ID.eq(userId))
                .and(WMS_CART.PRODUCT_ID.eq(dto.getProductId()));
        WmsCart existCart = cartMapper.selectOneByQuery(qw);

        if (existCart != null) {
            existCart.setQuantity(existCart.getQuantity() + (dto.getQuantity() != null ? dto.getQuantity() : 1));
            existCart.setUpdateTime(LocalDateTime.now());
            cartMapper.update(existCart);
        } else {
            WmsCart cart = new WmsCart();
            cart.setUserId(userId);
            cart.setProductId(dto.getProductId());
            cart.setQuantity(dto.getQuantity() != null ? dto.getQuantity() : 1);
            
            if (dto.getPrice() != null) {
                cart.setPrice(dto.getPrice());
            } else {
                WmsProduct product = productMapper.selectOneById(dto.getProductId());
                if (product != null) {
                    cart.setPrice(product.getPrice());
                }
            }
            
            cart.setSelected(true);
            cart.setCreateTime(LocalDateTime.now());
            cartMapper.insert(cart);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long userId, WmsCartUpdateDTO dto) {
        WmsCart cart = cartMapper.selectOneById(dto.getId());
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new RuntimeException("购物车商品不存在");
        }

        if (dto.getQuantity() != null) {
            if (dto.getQuantity() <= 0) {
                cartMapper.deleteById(dto.getId());
                return;
            }
            cart.setQuantity(dto.getQuantity());
        }

        if (dto.getSelected() != null) {
            cart.setSelected(dto.getSelected());
        }

        cart.setUpdateTime(LocalDateTime.now());
        cartMapper.update(cart);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long userId, Serializable id) {
        WmsCart cart = cartMapper.selectOneById(id);
        if (cart != null && cart.getUserId().equals(userId)) {
            cartMapper.deleteById(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clear(Long userId) {
        QueryWrapper qw = QueryWrapper.create()
                .where(WMS_CART.USER_ID.eq(userId));
        cartMapper.deleteByQuery(qw);
    }

    @Override
    public Integer count(Long userId) {
        QueryWrapper qw = QueryWrapper.create()
                .where(WMS_CART.USER_ID.eq(userId));
        return Math.toIntExact(cartMapper.selectCountByQuery(qw));
    }
}
