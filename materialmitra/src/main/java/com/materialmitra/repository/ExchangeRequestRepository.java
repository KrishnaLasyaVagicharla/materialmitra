package com.materialmitra.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.materialmitra.entity.ExchangeRequest;

public interface ExchangeRequestRepository extends JpaRepository<ExchangeRequest, Long> {

    List<ExchangeRequest> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);

    List<ExchangeRequest> findByListingSupplierIdOrderByCreatedAtDesc(Long supplierId);
}