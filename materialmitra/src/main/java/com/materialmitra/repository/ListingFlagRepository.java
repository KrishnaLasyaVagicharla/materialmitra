package com.materialmitra.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.materialmitra.entity.FlagStatus;
import com.materialmitra.entity.ListingFlag;

public interface ListingFlagRepository extends JpaRepository<ListingFlag, Long> {

    boolean existsByListingIdAndReporterId(Long listingId, Long reporterId);

    List<ListingFlag> findByStatusOrderByCreatedAtAsc(FlagStatus status);

    List<ListingFlag> findByListingIdAndStatus(Long listingId, FlagStatus status);
}