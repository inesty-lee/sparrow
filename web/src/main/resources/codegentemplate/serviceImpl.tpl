#set(isCacheExample = serviceImplConfig.cacheExample)
#set(primaryKey = table.getPrimaryKey().getProperty())
#set(entityClassName = table.buildEntityClassName())
#set(mapperVarName = firstCharToLowerCase(table.buildMapperClassName()))

package #(packageConfig.serviceImplPackage);

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import com.mybatisflex.core.paginate.Page;

import #(packageConfig.entityPackage).#(table.buildEntityClassName());
import #(packageConfig.servicePackage).#(table.buildServiceClassName());
import org.springframework.stereotype.Service;
import org.clean.common.exception.BusinessException;



/**
 * #(table.getComment()) 服务层实现。
 * @author #(javadocConfig.getAuthor())
 * @since #(javadocConfig.getSince())
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class #(table.buildServiceImplClassName()) implements #(table.buildServiceClassName()) {


    private final #(table.buildMapperClassName()) #(mapperVarName);


    @Override
    public Page<#(table.buildEntityClassName())> page(Page<#(table.buildEntityClassName())> page, #(table.buildEntityClassName()) dto) {
        return #(table.buildEntityClassName()).create().page(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add#(table.buildEntityClassName())(#(table.buildEntityClassName()) dto) {
        dto.save();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update#(table.buildEntityClassName())(#(table.buildEntityClassName()) dto) {
        dto.updateById();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete#(table.buildEntityClassName())(Serializable id) {
        #(table.buildEntityClassName()) entity = #(mapperVarName).selectOneById(id);
        if (entity == null) {
            throw new BusinessException("数据不存在");
        }
        #(mapperVarName).deleteById(id);
    }

}
