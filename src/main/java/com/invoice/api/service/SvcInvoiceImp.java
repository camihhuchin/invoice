package com.invoice.api.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.invoice.api.dto.ApiResponse;
import com.invoice.api.dto.DtoInvoiceList;
import com.invoice.api.entity.Invoice;
import com.invoice.api.entity.InvoiceItem;
import com.invoice.api.external.CartApi;
import com.invoice.api.external.ProductApi;
import com.invoice.api.external.dto.CartItemDto;
import com.invoice.api.external.dto.ProductDto;
import com.invoice.api.repository.RepoInvoice;
import com.invoice.api.repository.RepoInvoiceItem;
import com.invoice.commons.mapper.MapperInvoice;
import com.invoice.commons.util.JwtDecoder;
import com.invoice.exception.ApiException;
import com.invoice.exception.DBAccessException;

@Service
public class SvcInvoiceImp implements SvcInvoice {
	
	@Autowired
    private RepoInvoice repo;
	
	@Autowired
    private RepoInvoiceItem repoInvoiceItem;
	
	@Autowired
	private JwtDecoder jwtDecoder;
	
	@Autowired
	MapperInvoice mapper;
	
	@Autowired
	private CartApi cartApi;

	@Autowired
	private ProductApi productApi;

	@Override
	public List<DtoInvoiceList> findAll() {
		try {
			if(jwtDecoder.isAdmin()) {
				return mapper.toDtoList(repo.findAll());
			}else {
				Integer user_id = jwtDecoder.getUserId();
				return mapper.toDtoList(repo.findAllByUserId(user_id));
			}
		}catch (DataAccessException e) {
	        throw new DBAccessException();
	    }
	}

	@Override
	public Invoice findById(Integer id) {
		try {
			Invoice invoice = repo.findById(id).get();
			if(!jwtDecoder.isAdmin()) {
				Integer user_id = jwtDecoder.getUserId();
				if(invoice.getUser_id() != user_id) {
					throw new ApiException(HttpStatus.FORBIDDEN, "El token no es válido para consultar esta factura");
				}
			}
			return invoice;
		}catch (DataAccessException e) {
	        throw new DBAccessException();
	    }catch (NoSuchElementException e) {
			throw new ApiException(HttpStatus.NOT_FOUND, "El id de la factura no existe");
	    }
	}

	@Override
	public ApiResponse create() {
		try {
			Integer userId = jwtDecoder.getUserId();

	        List<CartItemDto> cart = cartApi.getCartItems(userId);

	        if (cart.isEmpty()) {
	            throw new ApiException(HttpStatus.BAD_REQUEST, "El carrito está vacío");
	        }

	        double totalGeneral = 0.0;
	        double subtotalGeneral = 0.0;
	        double taxesGeneral = 0.0;

	        Invoice invoice = new Invoice();
	        invoice.setUser_id(userId);
	        invoice.setStatus(1);
	        invoice = repo.save(invoice);  

	        for (CartItemDto item : cart) {

	            ProductDto product = productApi.getProductByGtin(item.getGtin());

	            if (product == null)
	                throw new ApiException(HttpStatus.NOT_FOUND, "Producto no encontrado: " + item.getGtin());

	            if (product.getStock() < item.getQuantity())
	                throw new ApiException(HttpStatus.BAD_REQUEST,
	                        "Stock insuficiente para " + product.getProduct());

	            double unit = product.getPrice();
	            double total = unit * item.getQuantity();
	            double taxes = total * 0.16;
	            double subtotal = total - taxes;

	            totalGeneral += total;
	            taxesGeneral += taxes;
	            subtotalGeneral += subtotal;

	            InvoiceItem invItem = new InvoiceItem();
	            invItem.setInvoice_id(invoice.getInvoice_id());
	            invItem.setGtin(item.getGtin());
	            invItem.setQuantity(item.getQuantity());
	            invItem.setUnit_price(unit);
	            invItem.setSubtotal(subtotal);
	            invItem.setTaxes(taxes);
	            invItem.setTotal(total);
	            invItem.setStatus(1);

	            repoInvoiceItem.save(invItem);

	            productApi.reduceStock(item.getGtin(), item.getQuantity());
	        }

	        invoice.setSubtotal(subtotalGeneral);
	        invoice.setTaxes(taxesGeneral);
	        invoice.setTotal(totalGeneral);
	        repo.save(invoice);

	        cartApi.emptyCart(userId);
	        
			return new ApiResponse("La factura ha sido registrada");
		}catch (DataAccessException e) {
	        throw new DBAccessException();
	    }
	}
}