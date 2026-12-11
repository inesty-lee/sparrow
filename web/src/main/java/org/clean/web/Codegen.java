package org.clean.web;

import com.mybatisflex.codegen.Generator;
import com.mybatisflex.codegen.config.GlobalConfig;
import com.mybatisflex.codegen.generator.GeneratorFactory;
import com.zaxxer.hikari.HikariDataSource;
import org.clean.web.generator.impl.JsApiGenerator;

public class Codegen {

    public static void main(String[] args) {
        // 配置数据源
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl("jdbc:mysql://localhost:3306/clean-admin?characterEncoding=utf8&autoReconnect=true&zeroDateTimeBehavior=convertToNull&useSSL=false&allowMultiQueries=true&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=Asia/Shanghai&nullCatalogMeansCurrent=true&allowPublicKeyRetrieval=true");
        dataSource.setUsername("root");
        dataSource.setPassword("root");

        //创建配置内容，两种风格都可以。
        GlobalConfig globalConfig = createGlobalConfigUseStyle1();
        //GlobalConfig globalConfig = createGlobalConfigUseStyle2();

        //通过 datasource 和 globalConfig 创建代码生成器
        Generator generator = new Generator(dataSource, globalConfig);
        GeneratorFactory.registerGenerator("jsapi", new JsApiGenerator());
        //生成后端代码
        generator.generate();
    }

    public static GlobalConfig createGlobalConfigUseStyle1() {
        ClassLoader classLoader = Codegen.class.getClassLoader();
        //创建配置内容
        GlobalConfig globalConfig = new GlobalConfig();
        globalConfig.getTemplateConfig()
                .setService(classLoader.getResource("codegentemplate/service.tpl").getPath())
                .setServiceImpl(classLoader.getResource("codegentemplate/serviceImpl.tpl").getPath())
                .setController(classLoader.getResource("codegentemplate/controller.tpl").getPath())
        ;
        //设置根包
        String rootPackage = "org.clean.system.demo.";
        globalConfig.setEntityPackage(rootPackage + "entity");
        globalConfig.setMapperPackage(rootPackage + "mapper");
        globalConfig.setServicePackage(rootPackage + "service");
        globalConfig.setServiceImplPackage(rootPackage + "service.impl");
        globalConfig.setControllerPackage(rootPackage + "controller");

        //设置表前缀和只生成哪些表
        globalConfig.setTablePrefix("");
        globalConfig.setGenerateTable("sys_role");



        //设置生成 entity 并启用 Lombok
        globalConfig.enableEntity()
                .setWithSwagger(true)
                .setWithLombok(true)
                .setWithActiveRecord(true);
        globalConfig.enableMapper();
        globalConfig.enableService();
        globalConfig.enableServiceImpl();
        globalConfig.enableController();
        return globalConfig;
    }


}