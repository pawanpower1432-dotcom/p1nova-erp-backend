package com.p1nova.erp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@ConfigurationPropertiesScan
@SpringBootApplication
public class P1NovaErpApplication {

    public static void main(String[] args) {
        SpringApplication.run(P1NovaErpApplication.class, args);
    }
}