package com.diu.bussystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DiuBusSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(DiuBusSystemApplication.class, args);
    }

}
