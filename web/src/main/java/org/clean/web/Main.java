package org.clean.web;

import org.mybatis.spring.annotation.MapperScan;
import org.mybatis.spring.annotation.MapperScans;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableAsync
@EnableScheduling
@EnableAspectJAutoProxy
@SpringBootApplication
@ComponentScan(basePackages = "org.clean")
@EntityScan(basePackages = "org.clean")
@MapperScans({
    @MapperScan("org.clean.system.**.mapper"),
    @MapperScan("org.clean.cms.**.mapper"),
    @MapperScan("org.clean.crm.**.mapper"),
    @MapperScan("org.clean.wms.**.mapper"),
    @MapperScan("org.clean.mes.**.mapper"),
})
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }
}
