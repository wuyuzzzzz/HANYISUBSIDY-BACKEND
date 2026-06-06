package com.xunyue.hanyi;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 寒衣补助申请系统 Spring Boot 启动类。
 * <p>
 * 本模块为后端 API 服务，提供学生申请、辅导员初审、管理员批次与终审等 REST 接口。
 * {@code @MapperScan} 扫描 com.xunyue.hanyi.mapper 包下的 MyBatis Mapper 接口并注册为 Bean。
 * </p>
 * <p>
 * 本地运行：在 backend 目录执行 {@code mvn spring-boot:run}，
 * 默认端口与数据库连接见 application.yml。
 * </p>
 */
@SpringBootApplication
@MapperScan("com.xunyue.hanyi.mapper")
public class HanyiApplication {

    /**
     * 应用入口：启动内嵌 Tomcat 并加载 Spring 容器。
     *
     * @param args 命令行参数，可传入 spring.profiles.active 等
     */
    public static void main(String[] args) {
        SpringApplication.run(HanyiApplication.class, args);
    }
}
