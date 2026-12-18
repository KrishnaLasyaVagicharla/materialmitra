package com.materialmitra.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.materialmitra.entity.Exchange;

import jakarta.persistence.LockModeType;

public interface ExchangeRepository extends JpaRepository<Exchange, Long> {

    Optional<Exchange> findByRequestId(Long requestId);
    List<Exchange> findByStatusOrderByUpdatedAtAsc(com.materialmitra.entity.ExchangeStatus status);

    List<Exchange> findByRequestBuyerIdOrderByCreatedAtDesc(Long buyerId);

    List<Exchange> findByRequestListingSupplierIdOrderByCreatedAtDesc(Long supplierId);

    // Locks the row so the two parties confirming at the same moment cannot clash
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Exchange e where e.id = :id")
    Optional<Exchange> findByIdForUpdate(@Param("id") Long id);
}