#set(tableComment = table.getComment())
#set(primaryKeyType = table.getPrimaryKey().getPropertySimpleType())
#set(entityClassName = table.buildEntityClassName())
#set(entityVarName = firstCharToLowerCase(entityClassName))
#set(serviceVarName = firstCharToLowerCase(table.buildServiceClassName()))
package #(packageConfig.controllerPackage);

import java.io.Serializable;
import com.doer.common.R;
import lombok.RequiredArgsConstructor;
import com.doer.common.log.LogBizType;
import com.doer.common.log.SysLog;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import #(packageConfig.entityPackage).#(entityClassName);
import #(packageConfig.servicePackage).#(table.buildServiceClassName());
#if(controllerConfig.restStyle)
import org.springframework.web.bind.annotation.RestController;
#else
import org.springframework.stereotype.Controller;
#end
#if(controllerConfig.superClass != null)
import #(controllerConfig.buildSuperClassImport());
#end
#if(withSwagger && swaggerVersion.getName() == "FOX")
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
#end
#if(withSwagger && swaggerVersion.getName() == "DOC")
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
#end
import java.util.List;

/**
 * #(tableComment) 控制层。
 *
 * @author #(javadocConfig.getAuthor())
 * @since #(javadocConfig.getSince())
 */
#if(controllerConfig.restStyle)
@RestController
#else
@Controller
#end
#if(withSwagger && swaggerVersion.getName() == "FOX")
@Api(tags = "#(tableComment)接口")
#end
#if(withSwagger && swaggerVersion.getName() == "DOC")
@Tag(name = "#(tableComment)接口")
#end
@RequestMapping("#(table.buildControllerRequestMappingPrefix())/#(firstCharToLowerCase(entityClassName))")
@RequiredArgsConstructor
public class #(table.buildControllerClassName()) #if(controllerConfig.superClass)extends #(controllerConfig.buildSuperClassName()) #end {

    private final #(table.buildServiceClassName()) #(serviceVarName);

    /**
     * 分页查询#(tableComment)。
     *
     * @param page 分页对象
     * @return 分页对象
     */
    @GetMapping("page")
    #if(withSwagger && swaggerVersion.getName() == "FOX")
    @ApiOperation("分页查询#(tableComment)")
    #end
    #if(withSwagger && swaggerVersion.getName() == "DOC")
    @Operation(description="分页查询#(tableComment)")
    #end
    public R<Page<#(entityClassName)>> page(#if(withSwagger && swaggerVersion.getName() == "FOX")@ApiParam("分页信息") #end #if(withSwagger && swaggerVersion.getName() == "DOC")@Parameter(description="分页信息")#end Page<#(entityClassName)> page, #(entityClassName) dto) {
        Page<#(entityClassName)> res = #(serviceVarName).page(page, dto);
        return R.ok(res);
    }

    @PostMapping("add")
    @ApiOperation("添加#(tableComment)")
    @SysLog(value = "添加#(tableComment)", bizType = LogBizType.INSERT)
    @SaCheckPermission("#(entityClassName):add")
    public R<?> add(@RequestBody #(entityClassName) dto) {
        #(serviceVarName).add#(entityClassName)(dto);
        return R.ok();
    }

    @PostMapping("update")
    @ApiOperation("更新#(tableComment)")
    @SysLog(value = "更新#(tableComment)", bizType = LogBizType.UPDATE)
    @SaCheckPermission("#(entityClassName):update")
    public R<?> update(@RequestBody #(entityClassName) dto) {
        #(serviceVarName).update#(entityClassName)(dto);
        return R.ok();
    }
    @GetMapping("delete")
    @ApiOperation("删除#(tableComment)")
    @SysLog(value = "删除#(tableComment)", bizType = LogBizType.DELETE)
    @SaCheckPermission("#(entityClassName):delete")
    public R<?> delete(@RequestParam Serializable id) {
        #(serviceVarName).delete#(entityClassName)(id);
        return R.ok();
    }
}
