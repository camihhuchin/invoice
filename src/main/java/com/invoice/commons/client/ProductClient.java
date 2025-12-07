package com.invoice.commons.client;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "product-api")
public interface ProductClient {

    @GetMapping("/cart-item/{userId}")
    List<CartItemDTO> getCartItems(@PathVariable("userId") Integer userId);

    @GetMapping("/product/{id}")
    ProductDTO getProduct(@PathVariable("id") Integer id);

    @PatchMapping("/product/{id}/update-stock")
    ApiResponse updateStock(
        @PathVariable("id") Integer id,
        @RequestBody StockUpdateRequest request
    );
}
