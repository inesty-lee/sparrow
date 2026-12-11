package org.clean.wms.barcode.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.wms.barcode.entity.WmsBarcode;

import java.io.Serializable;
import java.util.List;

public interface WmsBarcodeService {

    Page<WmsBarcode> page(Page<WmsBarcode> page);

    WmsBarcode getById(Serializable id);

    WmsBarcode getByBarcode(String barcode);

    List<WmsBarcode> list();

    void save(WmsBarcode barcode);

    void update(WmsBarcode barcode);

    void delete(Serializable id);

    String generateBarcode(Long productId, Integer barcodeType);
}
