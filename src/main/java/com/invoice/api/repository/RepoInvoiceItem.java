package com.invoice.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.invoice.api.entity.InvoiceItem;

@Repository
public interface RepoInvoiceItem extends JpaRepository<InvoiceItem, Integer> {

    @Query(value = "SELECT * FROM invoice_item WHERE invoice_id = :invoiceId AND status = 1",
           nativeQuery = true)
    List<InvoiceItem> findActiveItemsByInvoiceId(@Param("invoiceId") Integer invoiceId);
}

