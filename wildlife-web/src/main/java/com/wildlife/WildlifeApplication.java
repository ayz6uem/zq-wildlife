package com.wildlife;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.wildlife.mapper")
@EnableCaching
@EnableScheduling
public class WildlifeApplication {

    public static void main(String[] args) {
        SpringApplication.run(WildlifeApplication.class, args);
    }
}
