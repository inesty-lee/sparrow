package org.clean.web.generator.impl;

import com.mybatisflex.codegen.config.GlobalConfig;
import com.mybatisflex.codegen.entity.Table;
import com.mybatisflex.codegen.generator.IGenerator;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class JsApiGenerator implements IGenerator {

    @Override
    public String getTemplatePath() {
        return null;
    }

    @Override
    public void setTemplatePath(String templatePath) {

    }

    @Override
    public void generate(Table table, GlobalConfig globalConfig) {
        try {
            // 生成API文件
            generateApiFile(table, globalConfig);
            
            // 生成Vue页面文件
            generateVueFiles(table, globalConfig);
            
            log.info("前端代码生成完成: {}", table.getName());
        } catch (Exception e) {
            log.error("生成前端代码失败: {}", table.getName(), e);
        }
    }

    /**
     * 生成API JS文件
     */
    private void generateApiFile(Table table, GlobalConfig globalConfig) throws IOException {
        String moduleName = convertToCamelCase(table.getName().replaceFirst(globalConfig.getTablePrefix(), ""));
        String apiContent = generateApiContent(table, moduleName);
        
        // 确定API文件路径
        String apiFilePath = Paths.get(System.getProperty("user.dir"), "easy-ui", "src", "api", "model", "generated", moduleName + ".js").toString();
        
        // 创建目录
        File apiFile = new File(apiFilePath);
        apiFile.getParentFile().mkdirs();
        
        // 写入文件
        try (FileWriter writer = new FileWriter(apiFile)) {
            writer.write(apiContent);
        }
        
        log.info("API文件已生成: {}", apiFilePath);
    }

    /**
     * 生成Vue页面文件
     */
    private void generateVueFiles(Table table, GlobalConfig globalConfig) throws IOException {
        String moduleName = convertToCamelCase(table.getName().replaceFirst(globalConfig.getTablePrefix(), ""));
        String modulePath = Paths.get(System.getProperty("user.dir"), "easy-ui", "src", "views", "generated", moduleName).toString();
        
        // 创建目录
        File moduleDir = new File(modulePath);
        moduleDir.mkdirs();
        
        // 生成index.vue
        String indexContent = generateIndexVueContent(table, moduleName);
        File indexFile = new File(modulePath, "index.vue");
        try (FileWriter writer = new FileWriter(indexFile)) {
            writer.write(indexContent);
        }
        
        // 生成save.vue
        String saveContent = generateSaveVueContent(table, moduleName);
        File saveFile = new File(modulePath, "save.vue");
        try (FileWriter writer = new FileWriter(saveFile)) {
            writer.write(saveContent);
        }
        
        log.info("Vue页面文件已生成: {}", modulePath);
    }

    /**
     * 生成API文件内容
     */
    private String generateApiContent(Table table, String moduleName) {
        StringBuilder sb = new StringBuilder();
        sb.append("import http from \"@/utils/request\"\n\n");
        sb.append("export default {\n");
        
        // 分页查询
        sb.append("\tpage: {\n");
        sb.append("\t\turl: `/${moduleName}/page`,\n");
        sb.append("\t\tname: \"分页查询").append(getChineseName(moduleName)).append("\",\n");
        sb.append("\t\tget: async function (params) {\n");
        sb.append("\t\t\treturn await http.get(this.url, params);\n");
        sb.append("\t\t}\n");
        sb.append("\t},\n");
        
        // 列表查询
        sb.append("\tlist: {\n");
        sb.append("\t\turl: `/${moduleName}/list`,\n");
        sb.append("\t\tname: \"查询").append(getChineseName(moduleName)).append("列表\",\n");
        sb.append("\t\tget: async function (params) {\n");
        sb.append("\t\t\treturn await http.get(this.url, params);\n");
        sb.append("\t\t}\n");
        sb.append("\t},\n");
        
        // 新增
        sb.append("\tsave: {\n");
        sb.append("\t\turl: `/${moduleName}/save`,\n");
        sb.append("\t\tname: \"新增").append(getChineseName(moduleName)).append("\",\n");
        sb.append("\t\tpost: async function (data) {\n");
        sb.append("\t\t\treturn await http.post(this.url, data);\n");
        sb.append("\t\t}\n");
        sb.append("\t},\n");
        
        // 更新
        sb.append("\tupdate: {\n");
        sb.append("\t\turl: `/${moduleName}/update`,\n");
        sb.append("\t\tname: \"更新").append(getChineseName(moduleName)).append("\",\n");
        sb.append("\t\tpost: async function (data) {\n");
        sb.append("\t\t\treturn await http.post(this.url, data);\n");
        sb.append("\t\t}\n");
        sb.append("\t},\n");
        
        // 删除
        sb.append("\tdelete: {\n");
        sb.append("\t\turl: `/${moduleName}/delete`,\n");
        sb.append("\t\tname: \"删除").append(getChineseName(moduleName)).append("\",\n");
        sb.append("\t\tpost: async function (data) {\n");
        sb.append("\t\t\treturn await http.post(this.url, null, {params: data});\n");
        sb.append("\t\t}\n");
        sb.append("\t}\n");
        
        sb.append("}");
        
        return sb.toString();
    }

    /**
     * 生成index.vue内容
     */
    private String generateIndexVueContent(Table table, String moduleName) {
        StringBuilder sb = new StringBuilder();
        String className = capitalizeFirstLetter(moduleName);
        String chineseName = getChineseName(moduleName);
        
        // Template部分
        sb.append("<template>\n");
        sb.append("\t<el-container>\n");
        sb.append("\t\t<el-header>\n");
        sb.append("\t\t\t<div class=\"left-panel\">\n");
        sb.append("\t\t\t\t<el-button type=\"primary\" icon=\"el-icon-plus\" @click=\"showAddDialog()\"></el-button>\n");
        sb.append("\t\t\t\t<el-button icon=\"el-icon-refresh\" @click=\"refresh\"></el-button>\n");
        sb.append("\t\t\t</div>\n");
        sb.append("\t\t</el-header>\n");
        sb.append("\t\t<el-main class=\"nopadding\">\n");
        sb.append("\t\t\t<scTable ref=\"table\" :apiObj=\"list.apiObj\" row-key=\"id\" stripe>\n");
        
        // 动态生成表格列
        table.getColumns().forEach(column -> {
            if (!"id".equals(column.getName()) && !column.getName().endsWith("Time") && !"deleted".equals(column.getName())) {
                String columnName = column.getComment() != null ? column.getComment() : column.getName();
                sb.append("\t\t\t\t<el-table-column label=\"").append(columnName).append("\" prop=\"")
                  .append(column.getName()).append("\" width=\"120\"></el-table-column>\n");
            }
        });
        
        // 操作列
        sb.append("\t\t\t\t<el-table-column label=\"操作\" fixed=\"right\" align=\"right\" width=\"200\">\n");
        sb.append("\t\t\t\t\t<template #default=\"scope\">\n");
        sb.append("\t\t\t\t\t\t<el-button type=\"primary\" plain size=\"small\" @click=\"showEditDialog(scope.row)\">编辑</el-button>\n");
        sb.append("\t\t\t\t\t\t<el-popconfirm title=\"确定删除吗？\" @confirm=\"delItem(scope.row)\">\n");
        sb.append("\t\t\t\t\t\t\t<template #reference>\n");
        sb.append("\t\t\t\t\t\t\t\t<el-button plain type=\"danger\" size=\"small\">删除</el-button>\n");
        sb.append("\t\t\t\t\t\t\t</template>\n");
        sb.append("\t\t\t\t\t\t</el-popconfirm>\n");
        sb.append("\t\t\t\t\t</template>\n");
        sb.append("\t\t\t\t</el-table-column>\n");
        
        sb.append("\t\t\t</scTable>\n");
        sb.append("\t\t</el-main>\n");
        sb.append("\t</el-container>\n");
        sb.append("\t<save-dialog v-if=\"dialog.save\" ref=\"saveDialog\" @success=\"handleSaveSuccess\" @closed=\"dialog.save=false\"></save-dialog>\n");
        sb.append("</template>\n\n");
        
        // Script部分
        sb.append("<script>\n");
        sb.append("import saveDialog from './save'\n");
        sb.append("import listMix from '@/mixins/listMix'\n\n");
        sb.append("export default {\n");
        sb.append("\tname: '").append(className).append("Management',\n");
        sb.append("\tmixins: [listMix],\n");
        sb.append("\tcomponents: {\n");
        sb.append("\t\tsaveDialog\n");
        sb.append("\t},\n");
        sb.append("\tdata() {\n");
        sb.append("\t\treturn {\n");
        sb.append("\t\t\tparams: {},\n");
        sb.append("\t\t\tlist: {\n");
        sb.append("\t\t\t\tapiObj: this.$API.generated.").append(moduleName).append(".page\n");
        sb.append("\t\t\t}\n");
        sb.append("\t\t}\n");
        sb.append("\t},\n");
        sb.append("\tmethods: {\n");
        sb.append("\t\thandleSaveSuccess() {\n");
        sb.append("\t\t\tthis.$refs.table.refresh()\n");
        sb.append("\t\t},\n");
        sb.append("\t\tdelItem(row) {\n");
        sb.append("\t\t\tthis.$API.generated.").append(moduleName).append(".delete.post({ serializableId: row.id }).then(() => {\n");
        sb.append("\t\t\t\tthis.$message.success('删除成功')\n");
        sb.append("\t\t\t\tthis.$refs.table.refresh()\n");
        sb.append("\t\t\t}).catch(() => {})\n");
        sb.append("\t\t}\n");
        sb.append("\t}\n");
        sb.append("}\n");
        sb.append("</script>\n\n");
        
        // Style部分
        sb.append("<style scoped>\n");
        sb.append("</style>");
        
        return sb.toString();
    }

    /**
     * 生成save.vue内容
     */
    private String generateSaveVueContent(Table table, String moduleName) {
        StringBuilder sb = new StringBuilder();
        String className = capitalizeFirstLetter(moduleName);
        String chineseName = getChineseName(moduleName);
        
        // Template部分
        sb.append("<template>\n");
        sb.append("\t<el-dialog\n");
        sb.append("\t\tv-model=\"visible\"\n");
        sb.append("\t\t:title=\"mode === 'add' ? '添加").append(chineseName).append("' : '编辑").append(chineseName).append("'\"\n");
        sb.append("\t\twidth=\"550px\"\n");
        sb.append("\t\t:close-on-click-modal=\"false\"\n");
        sb.append("\t\t@closed=\"handleClosed\"\n");
        sb.append("\t>\n");
        sb.append("\t\t<el-form ref=\"formRef\" :model=\"form\" :rules=\"rules\" label-width=\"100px\">\n");
        
        // 动态生成表单字段
        table.getColumns().forEach(column -> {
            if (!"id".equals(column.getName()) && !"createTime".equals(column.getName()) && 
                !"updateTime".equals(column.getName()) && !"deleted".equals(column.getName()) &&
                !"version".equals(column.getName()) && !"createBy".equals(column.getName()) &&
                !"updateBy".equals(column.getName())) {
                String columnName = column.getComment() != null ? column.getComment() : column.getName();
                String fieldName = column.getName();
                
                sb.append("\t\t\t<el-form-item label=\"").append(columnName).append("\" prop=\"").append(fieldName).append("\">\n");
                
                // 根据字段类型选择合适的输入组件
                if (fieldName.contains("status") || fieldName.contains("state")) {
                    sb.append("\t\t\t\t<el-radio-group v-model=\"form.").append(fieldName).append("\">\n");
                    sb.append("\t\t\t\t\t<el-radio :label=\"1\">启用</el-radio>\n");
                    sb.append("\t\t\t\t\t<el-radio :label=\"0\">禁用</el-radio>\n");
                    sb.append("\t\t\t\t</el-radio-group>\n");
                } else if (fieldName.contains("remark") || fieldName.contains("content")) {
                    sb.append("\t\t\t\t<el-input v-model=\"form.").append(fieldName).append("\" type=\"textarea\" :rows=\"3\" placeholder=\"请输入")
                      .append(columnName).append("\" />\n");
                } else if (fieldName.contains("sort") || fieldName.contains("order")) {
                    sb.append("\t\t\t\t<el-input-number v-model=\"form.").append(fieldName).append("\" :min=\"0\" :max=\"999\" />\n");
                } else {
                    sb.append("\t\t\t\t<el-input v-model=\"form.").append(fieldName).append("\" placeholder=\"请输入")
                      .append(columnName).append("\" clearable />\n");
                }
                
                sb.append("\t\t\t</el-form-item>\n");
            }
        });
        
        sb.append("\t\t</el-form>\n\n");
        sb.append("\t\t<template #footer>\n");
        sb.append("\t\t\t<el-button @click=\"visible = false\">取消</el-button>\n");
        sb.append("\t\t\t<el-button type=\"primary\" @click=\"handleSubmit\" :loading=\"isSaving\">确定</el-button>\n");
        sb.append("\t\t</template>\n");
        sb.append("\t</el-dialog>\n");
        sb.append("</template>\n\n");
        
        // Script部分
        sb.append("<script>\n");
        sb.append("import formMix from '@/mixins/formMix'\n\n");
        sb.append("export default {\n");
        sb.append("\tname: '").append(className).append("Save',\n");
        sb.append("\tmixins: [formMix],\n");
        sb.append("\temits: ['success', 'closed'],\n");
        sb.append("\tdata() {\n");
        sb.append("\t\treturn {\n");
        sb.append("\t\t\tform: {\n");
        
        // 初始化表单数据
        table.getColumns().forEach(column -> {
            if (!"id".equals(column.getName()) && !"createTime".equals(column.getName()) && 
                !"updateTime".equals(column.getName()) && !"deleted".equals(column.getName()) &&
                !"version".equals(column.getName()) && !"createBy".equals(column.getName()) &&
                !"updateBy".equals(column.getName())) {
                String defaultValue = getDefaultValue(column);
                sb.append("\t\t\t\t").append(column.getName()).append(": ").append(defaultValue).append(",\n");
            }
        });
        
        sb.append("\t\t\t},\n");
        sb.append("\t\t\trules: {\n");
        
        // 生成验证规则
        table.getColumns().forEach(column -> {
            if (!"id".equals(column.getName()) && !"createTime".equals(column.getName()) && 
                !"updateTime".equals(column.getName()) && !"deleted".equals(column.getName()) &&
                !"version".equals(column.getName()) && !"createBy".equals(column.getName()) &&
                !"updateBy".equals(column.getName())) {
                if (isRequiredField(column)) {
                    String columnName = column.getComment() != null ? column.getComment() : column.getName();
                    sb.append("\t\t\t\t").append(column.getName()).append(": [\n");
                    sb.append("\t\t\t\t\t{ required: true, message: '请输入").append(columnName).append("', trigger: 'blur' }\n");
                    sb.append("\t\t\t\t],\n");
                }
            }
        });
        
        sb.append("\t\t\t}\n");
        sb.append("\t\t}\n");
        sb.append("\t},\n");
        sb.append("\tmethods: {\n");
        sb.append("\t\topen(mode = 'add') {\n");
        sb.append("\t\t\tthis.mode = mode\n");
        sb.append("\t\t\tthis.visible = true\n");
        sb.append("\t\t\tif (mode === 'add') {\n");
        sb.append("\t\t\t\tthis.resetForm()\n");
        sb.append("\t\t\t}\n");
        sb.append("\t\t\treturn this\n");
        sb.append("\t\t},\n\n");
        sb.append("\t\tsetData(data) {\n");
        sb.append("\t\t\tthis.$nextTick(() => {\n");
        sb.append("\t\t\t\tObject.assign(this.form, {\n");
        
        table.getColumns().forEach(column -> {
            if (!"id".equals(column.getName()) && !"createTime".equals(column.getName()) && 
                !"updateTime".equals(column.getName()) && !"deleted".equals(column.getName()) &&
                !"version".equals(column.getName()) && !"createBy".equals(column.getName()) &&
                !"updateBy".equals(column.getName())) {
                sb.append("\t\t\t\t\t").append(column.getName()).append(": data.").append(column.getName()).append(",\n");
            }
        });
        
        sb.append("\t\t\t\t})\n");
        sb.append("\t\t\t})\n");
        sb.append("\t\t\treturn this\n");
        sb.append("\t\t},\n\n");
        sb.append("\t\tresetForm() {\n");
        sb.append("\t\t\tthis.form = {\n");
        
        table.getColumns().forEach(column -> {
            if (!"id".equals(column.getName()) && !"createTime".equals(column.getName()) && 
                !"updateTime".equals(column.getName()) && !"deleted".equals(column.getName()) &&
                !"version".equals(column.getName()) && !"createBy".equals(column.getName()) &&
                !"updateBy".equals(column.getName())) {
                String defaultValue = getDefaultValue(column);
                sb.append("\t\t\t\t").append(column.getName()).append(": ").append(defaultValue).append(",\n");
            }
        });
        
        sb.append("\t\t\t}\n");
        sb.append("\t\t\tthis.$nextTick(() => {\n");
        sb.append("\t\t\t\tthis.$refs.formRef?.clearValidate()\n");
        sb.append("\t\t\t})\n");
        sb.append("\t\t},\n\n");
        sb.append("\t\thandleSubmit() {\n");
        sb.append("\t\t\tthis.$refs.formRef.validate(async (valid) => {\n");
        sb.append("\t\t\t\tif (valid) {\n");
        sb.append("\t\t\t\t\tthis.isSaving = true\n");
        sb.append("\t\t\t\t\ttry {\n");
        sb.append("\t\t\t\t\t\tif (this.mode === 'add') {\n");
        sb.append("\t\t\t\t\t\t\tawait this.$API.generated.").append(moduleName).append(".save.post(this.form)\n");
        sb.append("\t\t\t\t\t\t} else {\n");
        sb.append("\t\t\t\t\t\t\tawait this.$API.generated.").append(moduleName).append(".update.post(this.form)\n");
        sb.append("\t\t\t\t\t\t}\n");
        sb.append("\t\t\t\t\t\tthis.$message.success(this.mode === 'add' ? '添加成功' : '更新成功')\n");
        sb.append("\t\t\t\t\t\tthis.visible = false\n");
        sb.append("\t\t\t\t\t\tthis.$emit('success', this.form, this.mode)\n");
        sb.append("\t\t\t\t\t} catch (error) {\n");
        sb.append("\t\t\t\t\t\t// 错误已在拦截器处理\n");
        sb.append("\t\t\t\t\t} finally {\n");
        sb.append("\t\t\t\t\t\tthis.isSaving = false\n");
        sb.append("\t\t\t\t\t}\n");
        sb.append("\t\t\t\t}\n");
        sb.append("\t\t\t})\n");
        sb.append("\t\t},\n\n");
        sb.append("\t\thandleClosed() {\n");
        sb.append("\t\t\tthis.resetForm()\n");
        sb.append("\t\t\tthis.$emit('closed')\n");
        sb.append("\t\t}\n");
        sb.append("\t}\n");
        sb.append("}\n");
        sb.append("</script>");
        
        return sb.toString();
    }

    /**
     * 将下划线命名转换为驼峰命名
     */
    private String convertToCamelCase(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        StringBuilder result = new StringBuilder();
        boolean capitalizeNext = false;
        for (char c : str.toCharArray()) {
            if (c == '_') {
                capitalizeNext = true;
            } else if (capitalizeNext) {
                result.append(Character.toUpperCase(c));
                capitalizeNext = false;
            } else {
                result.append(Character.toLowerCase(c));
            }
        }
        return result.toString();
    }

    /**
     * 首字母大写
     */
    private String capitalizeFirstLetter(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }

    /**
     * 获取中文名称（简单映射）
     */
    private String getChineseName(String moduleName) {
        Map<String, String> nameMap = new HashMap<>();
        nameMap.put("user", "用户");
        nameMap.put("role", "角色");
        nameMap.put("menu", "菜单");
        nameMap.put("dept", "部门");
        nameMap.put("post", "岗位");
        nameMap.put("dict", "字典");
        nameMap.put("log", "日志");
        nameMap.put("article", "文章");
        nameMap.put("category", "分类");
        nameMap.put("tag", "标签");
        
        // 默认返回模块名
        return nameMap.getOrDefault(moduleName.toLowerCase(), moduleName);
    }

    /**
     * 获取字段默认值
     */
    private String getDefaultValue(com.mybatisflex.codegen.entity.Column column) {
        String type = column.getPropertyType();
        if (type.equals("String")) {
            return "\"\"";
        } else if (type.equals("Integer") || type.equals("Long")) {
            if (column.getName().contains("status") || column.getName().contains("state")) {
                return "1";
            }
            return "0";
        } else if (type.equals("Boolean")) {
            return "false";
        }
        return "\"\"";
    }

    /**
     * 判断字段是否为必填字段
     */
    private boolean isRequiredField(com.mybatisflex.codegen.entity.Column column) {
        // 简单规则：名称字段通常为必填
        String name = column.getName().toLowerCase();
        return name.contains("name") || name.contains("title") || name.contains("code");
    }
}