package com.it_springboot;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.it_springboot.mapper")
public class ItSpringbootApplication {

    public static void main(String[] args) {
        SpringApplication.run(ItSpringbootApplication.class, args);
    }
}