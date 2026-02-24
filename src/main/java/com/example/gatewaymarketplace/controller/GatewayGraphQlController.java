package com.example.gatewaymarketplace.controller;

import com.example.gatewaymarketplace.client.OrderClient;
import com.example.gatewaymarketplace.client.ProductClient;
import com.example.gatewaymarketplace.dto.OrderResponseDto;
import com.example.gatewaymarketplace.dto.ProductResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class GatewayGraphQlController {

    private final OrderClient orderClient;
    private final ProductClient productClient;

    @QueryMapping
    public List<ProductResponseDto> findAll() {
        return productClient.findAll();
    }

    @QueryMapping
    public OrderResponseDto findById(@Argument Long id){
        return orderClient.findById(id);
    }
}
