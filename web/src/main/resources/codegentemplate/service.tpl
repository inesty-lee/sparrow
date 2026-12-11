package #(packageConfig.servicePackage);

import java.io.Serializable;
import com.mybatisflex.core.paginate.Page;
import #(packageConfig.entityPackage).#(table.buildEntityClassName());

/**
 * #(table.getComment()) 服务层。
 *
 * @author #(javadocConfig.getAuthor())
 * @since #(javadocConfig.getSince())
 */
public interface #(table.buildServiceClassName()) {
    /**
    * 分页查询#(table.getComment())
    */
    Page<#(table.buildEntityClassName())> page(Page<#(table.buildEntityClassName())> page, #(table.buildEntityClassName()) dto);
    /**
    * 添加#(table.getComment())
    */
    void add#(table.buildEntityClassName())(#(table.buildEntityClassName()) dto);
    /**
    * 修改#(table.getComment())
    */
    void update#(table.buildEntityClassName())(#(table.buildEntityClassName()) dto);
    /**
    * 删除#(table.getComment())
    */
    void delete#(table.buildEntityClassName())(Serializable id);
}
