package com.materialmitra.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.materialmitra.entity.ExchangeRequest;

public interface ExchangeRequestRepository extends JpaRepository<ExchangeRequest, Long> {

    List<ExchangeRequest> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);

    List<ExchangeRequest> findByListingSupplierIdOrderByCreatedAtDesc(Long supplierId);

    @Query("select r.listing.category, r.listing.unit, sum(r.requestedQty) from ExchangeRequest r "
         + "where r.createdAt >= :from and r.createdAt < :to "
         + "group by r.listing.category, r.listing.unit")
    List<Object[]> sumRequested(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}