package com.regularpayments.business;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;


@SpringBootApplication
@EnableFeignClients
public class BusinessLogicServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BusinessLogicServiceApplication.class, args);
    }
}
