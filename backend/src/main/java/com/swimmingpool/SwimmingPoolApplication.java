package com.swimmingpool;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.swimmingpool.mapper")
public class SwimmingPoolApplication {
    public static void main(String[] args) {
        SpringApplication.run(SwimmingPoolApplication.class, args);
    }
}

