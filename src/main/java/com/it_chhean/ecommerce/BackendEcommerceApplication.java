package com.it_chhean.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class BackendEcommerceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendEcommerceApplication.class, args);
    }

}
