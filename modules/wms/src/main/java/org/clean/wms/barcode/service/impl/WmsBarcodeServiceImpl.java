package org.clean.wms.barcode.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.wms.barcode.entity.WmsBarcode;
import org.clean.wms.barcode.mapper.WmsBarcodeMapper;
import org.clean.wms.barcode.service.WmsBarcodeService;
import org.clean.wms.product.entity.WmsProduct;
import org.clean.wms.product.mapper.WmsProductMapper;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.clean.wms.barcode.entity.table.WmsBarcodeTableDef.WMS_BARCODE;

@Service
@RequiredArgsConstructor
public class WmsBarcodeServiceImpl implements WmsBarcodeService {

    private final WmsBarcodeMapper barcodeMapper;
    private final WmsProductMapper productMapper;

    @Override
    public Page<WmsBarcode> page(Page<WmsBarcode> page) {
        QueryWrapper qw = QueryWrapper.create()
                .from(WMS_BARCODE)
                .where(WMS_BARCODE.ID.isNotNull())
                .orderBy(WMS_BARCODE.CREATE_TIME.desc());
        return barcodeMapper.paginate(page, qw);
    }

    @Override
    public WmsBarcode getById(Serializable id) {
        return barcodeMapper.selectOneById(id);
    }

    @Override
    public WmsBarcode getByBarcode(String barcode) {
        QueryWrapper qw = QueryWrapper.create()
                .where(WMS_BARCODE.BARCODE.eq(barcode));
        return barcodeMapper.selectOneByQuery(qw);
    }

    @Override
    public List<WmsBarcode> list() {
        return barcodeMapper.selectAll();
    }

    @Override
    public void save(WmsBarcode barcode) {
        barcode.setCreateTime(LocalDateTime.now());
        barcodeMapper.insert(barcode);
    }

    @Override
    public void update(WmsBarcode barcode) {
        barcode.setUpdateTime(LocalDateTime.now());
        barcodeMapper.update(barcode);
    }

    @Override
    public void delete(Serializable id) {
        barcodeMapper.deleteById(id);
    }

    @Override
    public String generateBarcode(Long productId, Integer barcodeType) {
        WmsProduct product = productMapper.selectOneById(productId);
        if (product == null) {
            throw new RuntimeException("产品不存在");
        }

        String barcode;
        if (barcodeType == 4) {
            barcode = generateEAN13();
        } else {
            barcode = UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
        }

        WmsBarcode barcodeEntity = new WmsBarcode();
        barcodeEntity.setBarcode(barcode);
        barcodeEntity.setBarcodeType(barcodeType);
        barcodeEntity.setProductId(productId);
        barcodeEntity.setProductName(product.getName());
        barcodeEntity.setSpec(product.getSpec());
        barcodeEntity.setStatus(1);
        barcodeEntity.setCreateTime(LocalDateTime.now());
        barcodeMapper.insert(barcodeEntity);

        return barcode;
    }

    private String generateEAN13() {
        String prefix = "690";
        String random = String.format("%09d", (int) (Math.random() * 1000000000));
        String code = prefix + random;
        int checkDigit = calculateEAN13CheckDigit(code);
        return code + checkDigit;
    }

    private int calculateEAN13CheckDigit(String code) {
        int sum = 0;
        for (int i = 0; i < code.length(); i++) {
            int digit = Character.getNumericValue(code.charAt(i));
            if (i % 2 == 0) {
                sum += digit;
            } else {
                sum += digit * 3;
            }
        }
        int checkDigit = 10 - (sum % 10);
        return checkDigit == 10 ? 0 : checkDigit;
    }
}
