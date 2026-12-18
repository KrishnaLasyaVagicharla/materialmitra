package com.materialmitra.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.materialmitra.entity.Exchange;

public interface ExchangeRepository extends JpaRepository<Exchange, Long> {

    Optional<Exchange> findByRequestId(Long requestId);

    List<Exchange> findByRequestBuyerIdOrderByCreatedAtDesc(Long buyerId);

    List<Exchange> findByRequestListingSupplierIdOrderByCreatedAtDesc(Long supplierId);
}