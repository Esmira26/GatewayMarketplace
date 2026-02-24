package com.example.gatewaymarketplace.client;

import com.example.gatewaymarketplace.dto.ProductResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "product-service", url = "${product.service.url}")
public interface ProductClient {
    @GetMapping
    List<ProductResponseDto> findAll();
}
