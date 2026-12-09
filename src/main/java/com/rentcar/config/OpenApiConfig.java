package com.rentcar.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 接口文档配置
 * 访问地址：http://localhost:8080/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI carRentalOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("汽车租赁管理系统 API 文档")
                .description("汽车租赁管理系统后端 RESTful 接口，包含用户、车辆、订单、评价、轮播图、分类与统计接口")
                .version("1.0.0")
                .contact(new Contact().name("沈明伟")));
    }
}
