package com.rentcar;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 汽车租赁管理系统启动类
 */
@EnableScheduling
@SpringBootApplication
@MapperScan("com.rentcar.mapper")
public class CarRentalApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(CarRentalApplication.class, args);
        String port = context.getEnvironment().getProperty("server.port", "8080");
        String base = "http://localhost:" + port;
        System.out.println();
        System.out.println("========================================================");
        System.out.println("  驰行汽车租赁管理系统启动成功");
        System.out.println("  前台首页：" + base + "/index.html");
        System.out.println("  管理后台：" + base + "/admin/index.html");
        System.out.println("  接口文档：" + base + "/swagger-ui.html");
        System.out.println("  演示账号：admin / 123456（管理员）、zhangsan / 123456（普通用户）");
        System.out.println("========================================================");
    }
}
