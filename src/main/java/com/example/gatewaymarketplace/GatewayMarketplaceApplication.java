package com.example.gatewaymarketplace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class GatewayMarketplaceApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayMarketplaceApplication.class, args);
    }

}
