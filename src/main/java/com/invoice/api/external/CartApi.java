package com.invoice.api.external;

import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.invoice.api.external.dto.CartItemDto;

@Service
public class CartApi {

    private static final String CART_API_URL = "http://localhost:8080/cart-item";

    private final RestTemplate restTemplate = new RestTemplate();

    public List<CartItemDto> getCartItems(Integer userId) {

        HttpHeaders headers = new HttpHeaders();
        headers.set("userId", userId.toString());
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<CartItemDto[]> response =
                restTemplate.exchange(
                        CART_API_URL,
                        HttpMethod.GET,
                        entity,
                        CartItemDto[].class
                );

        return Arrays.asList(response.getBody());
    }

    public void emptyCart(Integer userId) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("userId", userId.toString());
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        restTemplate.exchange(
                CART_API_URL,
                HttpMethod.DELETE,
                entity,
                Void.class
        );
    }
}

