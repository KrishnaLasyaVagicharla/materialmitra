package com.materialmitra.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.materialmitra.entity.ListingStatus;
import com.materialmitra.entity.MaterialListing;

public interface ListingRepository extends JpaRepository<MaterialListing, Long>,
        JpaSpecificationExecutor<MaterialListing> {

    List<MaterialListing> findBySupplierIdOrderByCreatedAtDesc(Long supplierId);

    List<MaterialListing> findByStatusOrderByCreatedAtDesc(ListingStatus status);
}