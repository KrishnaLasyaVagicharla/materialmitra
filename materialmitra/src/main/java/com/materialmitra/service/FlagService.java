package com.materialmitra.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.materialmitra.dto.FlagResponse;
import com.materialmitra.entity.FlagStatus;
import com.materialmitra.entity.ListingFlag;
import com.materialmitra.entity.ListingStatus;
import com.materialmitra.entity.MaterialListing;
import com.materialmitra.entity.User;
import com.materialmitra.exception.BusinessException;
import com.materialmitra.exception.ConflictException;
import com.materialmitra.repository.ListingFlagRepository;
import com.materialmitra.repository.ListingRepository;
import com.materialmitra.repository.UserRepository;

@Service
public class FlagService {

    private final ListingFlagRepository flagRepository;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;

    public FlagService(ListingFlagRepository flagRepository,
                       ListingRepository listingRepository,
                       UserRepository userRepository) {
        this.flagRepository = flagRepository;
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public FlagResponse flag(String email, Long listingId, String reason) {
        User reporter = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("User not found"));
        MaterialListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new BusinessException("Listing not found"));

        if (listing.getSupplier().getId().equals(reporter.getId())) {
            throw new BusinessException("You cannot flag your own listing");
        }
        if (flagRepository.existsByListingIdAndReporterId(listingId, reporter.getId())) {
            throw new ConflictException("You have already flagged this listing");
        }

        ListingFlag flag = new ListingFlag();
        flag.setListing(listing);
        flag.setReporter(reporter);
        flag.setReason(reason.trim());
        flag.setStatus(FlagStatus.OPEN);
        flagRepository.save(flag);

        // Hide the listing from search while the verifier reviews it
        if (listing.getStatus() == ListingStatus.ACTIVE) {
            listing.setStatus(ListingStatus.UNDER_REVIEW);
            listingRepository.save(listing);
        }
        return new FlagResponse(flag);
    }

    @Transactional(readOnly = true)
    public List<FlagResponse> openFlags() {
        return flagRepository.findByStatusOrderByCreatedAtAsc(FlagStatus.OPEN)
                .stream().map(FlagResponse::new).toList();
    }

    @Transactional
    public FlagResponse review(Long flagId, FlagStatus decision, String note) {
        if (decision != FlagStatus.UPHELD && decision != FlagStatus.DISMISSED) {
            throw new BusinessException("Decision must be UPHELD or DISMISSED");
        }
        ListingFlag flag = flagRepository.findById(flagId)
                .orElseThrow(() -> new BusinessException("Flag not found"));
        if (flag.getStatus() != FlagStatus.OPEN) {
            throw new BusinessException("This flag has already been reviewed");
        }

        flag.setStatus(decision);
        flag.setVerifierNote(note.trim());
        flag.setReviewedAt(LocalDateTime.now());
        flagRepository.save(flag);

        MaterialListing listing = flag.getListing();
        if (decision == FlagStatus.UPHELD) {
            listing.setStatus(ListingStatus.REMOVED);
            listingRepository.save(listing);
        } else {
            boolean otherOpen = !flagRepository
                    .findByListingIdAndStatus(listing.getId(), FlagStatus.OPEN).isEmpty();
            boolean hasStock = listing.getAvailableQuantity().signum() > 0;
            if (!otherOpen && listing.getStatus() == ListingStatus.UNDER_REVIEW) {
                listing.setStatus(hasStock ? ListingStatus.ACTIVE : ListingStatus.FULLY_RESERVED);
                listingRepository.save(listing);
            }
        }
        return new FlagResponse(flag);
    }
}