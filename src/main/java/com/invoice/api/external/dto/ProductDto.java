package com.invoice.api.external.dto;

public class ProductDto {
	private Integer product_id;
    private String gtin;
    private String product;
    private Double price;
    private Integer status;
    private Integer stock;
    
	public Integer getProductId() {
		return product_id;
	}
	public void setProductId(Integer productId) {
		this.product_id = productId;
	}
	public String getGtin() {
		return gtin;
	}
	public void setGtin(String gtin) {
		this.gtin = gtin;
	}
	public String getProduct() {
		return product;
	}
	public void setProduct(String product) {
		this.product = product;
	}
	public Double getPrice() {
		return price;
	}
	public void setPrice(Double price) {
		this.price = price;
	}
	public Integer getStock() {
		return stock;
	}
	public void setStock(Integer stock) {
		this.stock = stock;
	}
    
    
}
