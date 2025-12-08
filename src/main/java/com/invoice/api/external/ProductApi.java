package com.invoice.api.external;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.invoice.api.dto.ApiResponse;
import com.invoice.api.external.dto.ProductDto;

@Service
public class ProductApi {

	private static final String PRODUCT_API_URL = "http://localhost:8080/product";

    private final RestTemplate restTemplate = new RestTemplate();

    public ProductDto getProductByGtin(String gtin) {
        String url = PRODUCT_API_URL + "/gtin/" + gtin;
        return restTemplate.getForObject(url, ProductDto.class);
    }

    public void reduceStock(String gtin, Integer qty) {
        String url = PRODUCT_API_URL + "/" + gtin + "/reduce-stock?quantity=" + qty;
        restTemplate.patchForObject(url, null, ApiResponse.class);
    }
}

