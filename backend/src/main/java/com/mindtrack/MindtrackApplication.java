package com.mindtrack;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.mindtrack.mapper")
public class MindtrackApplication {
    public static void main(String[] args) {
        SpringApplication.run(MindtrackApplication.class, args);
    }
}
