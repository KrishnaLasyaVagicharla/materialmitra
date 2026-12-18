package com.materialmitra.dto;

import java.time.LocalDateTime;

import com.materialmitra.entity.FlagStatus;
import com.materialmitra.entity.ListingFlag;
import com.materialmitra.entity.ListingStatus;

import lombok.Getter;

@Getter
public class FlagResponse {

    private final Long id;
    private final Long listingId;
    private final String listingTitle;
    private final ListingStatus listingStatus;
    private final String reporterName;
    private final String reason;
    private final FlagStatus status;
    private final String verifierNote;
    private final LocalDateTime createdAt;

    public FlagResponse(ListingFlag f) {
        this.id = f.getId();
        this.listingId = f.getListing().getId();
        this.listingTitle = f.getListing().getTitle();
        this.listingStatus = f.getListing().getStatus();
        this.reporterName = f.getReporter().getName();
        this.reason = f.getReason();
        this.status = f.getStatus();
        this.verifierNote = f.getVerifierNote();
        this.createdAt = f.getCreatedAt();
    }
}