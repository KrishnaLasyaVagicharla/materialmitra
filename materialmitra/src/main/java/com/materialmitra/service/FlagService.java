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
import com.materialmitra.entity.Role;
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
    private final NotificationService notificationService;

    public FlagService(ListingFlagRepository flagRepository,
                       ListingRepository listingRepository,
                       UserRepository userRepository,
                       NotificationService notificationService) {
        this.flagRepository = flagRepository;
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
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

        notificationService.notify(listing.getSupplier(),
                "Your listing " + listing.getTitle() + " was flagged and is under review");
        userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.VERIFIER)
                .forEach(v -> notificationService.notify(v,
                        "New flag on listing " + listing.getTitle() + " needs your review"));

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

        String outcome = decision == FlagStatus.UPHELD
                ? "was removed after review" : "was reviewed and restored";
        notificationService.notify(listing.getSupplier(),
                "Your listing " + listing.getTitle() + " " + outcome);
        notificationService.notify(flag.getReporter(),
                "The listing " + listing.getTitle() + " you reported " + outcome);

        return new FlagResponse(flag);
    }
}