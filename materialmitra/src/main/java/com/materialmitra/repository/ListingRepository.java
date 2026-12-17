package com.materialmitra.repository;

import java.util.List;

import java.util.Optional;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.materialmitra.entity.ListingStatus;
import com.materialmitra.entity.MaterialListing;

public interface ListingRepository extends JpaRepository<MaterialListing, Long>,
        JpaSpecificationExecutor<MaterialListing> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from MaterialListing l where l.id = :id")
    Optional<MaterialListing> findByIdForUpdate(@Param("id") Long id);

    List<MaterialListing> findBySupplierIdOrderByCreatedAtDesc(Long supplierId);

    List<MaterialListing> findByStatusOrderByCreatedAtDesc(ListingStatus status);
}