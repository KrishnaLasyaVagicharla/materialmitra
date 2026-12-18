package com.materialmitra.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.materialmitra.entity.Exchange;
import com.materialmitra.entity.ExchangeStatus;

import jakarta.persistence.LockModeType;

public interface ExchangeRepository extends JpaRepository<Exchange, Long> {

    Optional<Exchange> findByRequestId(Long requestId);

    List<Exchange> findByRequestBuyerIdOrderByCreatedAtDesc(Long buyerId);

    List<Exchange> findByRequestListingSupplierIdOrderByCreatedAtDesc(Long supplierId);

    List<Exchange> findByStatusOrderByUpdatedAtAsc(ExchangeStatus status);

    // Locks the row so the two parties confirming at the same moment cannot clash
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Exchange e where e.id = :id")
    Optional<Exchange> findByIdForUpdate(@Param("id") Long id);

    @Query("select e.request.listing.category, e.request.listing.unit, sum(e.agreedQty) from Exchange e "
         + "where e.createdAt >= :from and e.createdAt < :to "
         + "and e.status <> com.materialmitra.entity.ExchangeStatus.CANCELLED "
         + "group by e.request.listing.category, e.request.listing.unit")
    List<Object[]> sumReserved(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}