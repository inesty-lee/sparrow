package org.clean.wms.stock.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.clean.wms.stock.entity.WmsStock;

@Mapper
public interface WmsStockMapper extends BaseMapper<WmsStock> {
}
