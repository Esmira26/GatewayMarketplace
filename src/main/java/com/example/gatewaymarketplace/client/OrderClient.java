package com.example.gatewaymarketplace.client;

import com.example.gatewaymarketplace.dto.OrderResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "order-service", url = "${order.service.url}")
public interface OrderClient {

    @GetMapping("/{id}")
    OrderResponseDto findById(@PathVariable Long id);
}
