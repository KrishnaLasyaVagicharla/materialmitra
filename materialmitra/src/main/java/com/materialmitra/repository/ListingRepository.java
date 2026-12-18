package com.materialmitra.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.materialmitra.entity.ListingStatus;
import com.materialmitra.entity.MaterialListing;

import jakarta.persistence.LockModeType;

public interface ListingRepository extends JpaRepository<MaterialListing, Long>,
        JpaSpecificationExecutor<MaterialListing> {

    List<MaterialListing> findBySupplierIdOrderByCreatedAtDesc(Long supplierId);

    List<MaterialListing> findByStatusOrderByCreatedAtDesc(ListingStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from MaterialListing l where l.id = :id")
    Optional<MaterialListing> findByIdForUpdate(@Param("id") Long id);

    @Query("select l.category, l.unit, sum(l.totalQuantity) from MaterialListing l "
         + "where l.createdAt >= :from and l.createdAt < :to "
         + "and l.status <> com.materialmitra.entity.ListingStatus.REMOVED "
         + "group by l.category, l.unit")
    List<Object[]> sumListed(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}