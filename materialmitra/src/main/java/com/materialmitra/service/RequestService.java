package com.materialmitra.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.materialmitra.dto.CounterRequestDto;
import com.materialmitra.dto.CreateRequestDto;
import com.materialmitra.dto.RequestResponse;
import com.materialmitra.entity.Exchange;
import com.materialmitra.entity.ExchangeRequest;
import com.materialmitra.entity.ExchangeStatus;
import com.materialmitra.entity.ListingStatus;
import com.materialmitra.entity.MaterialListing;
import com.materialmitra.entity.NegotiationAction;
import com.materialmitra.entity.RequestNegotiation;
import com.materialmitra.entity.RequestStatus;
import com.materialmitra.entity.User;
import com.materialmitra.exception.BusinessException;
import com.materialmitra.repository.ExchangeRepository;
import com.materialmitra.repository.ExchangeRequestRepository;
import com.materialmitra.repository.ListingRepository;
import com.materialmitra.repository.RequestNegotiationRepository;
import com.materialmitra.repository.UserRepository;

@Service
public class RequestService {

    private final ExchangeRequestRepository requestRepository;
    private final RequestNegotiationRepository negotiationRepository;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final ExchangeRepository exchangeRepository;
    private final NotificationService notificationService;

    public RequestService(ExchangeRequestRepository requestRepository,
                          RequestNegotiationRepository negotiationRepository,
                          ListingRepository listingRepository,
                          UserRepository userRepository,
                          ExchangeRepository exchangeRepository,
                          NotificationService notificationService) {
        this.requestRepository = requestRepository;
        this.negotiationRepository = negotiationRepository;
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        this.exchangeRepository = exchangeRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public RequestResponse create(String buyerEmail, CreateRequestDto dto) {
        User buyer = userRepository.findByEmail(buyerEmail)
                .orElseThrow(() -> new BusinessException("Buyer not found"));

        MaterialListing listing = listingRepository.findById(dto.getListingId())
                .orElseThrow(() -> new BusinessException("Listing not found"));

        if (listing.getStatus() != ListingStatus.ACTIVE) {
            throw new BusinessException("This listing is not open for requests");
        }
        if (listing.getSupplier().getId().equals(buyer.getId())) {
            throw new BusinessException("You cannot request your own listing");
        }
        if (dto.getQuantity().compareTo(listing.getAvailableQuantity()) > 0) {
            throw new BusinessException("Requested quantity is more than the available quantity");
        }

        ExchangeRequest request = new ExchangeRequest();
        request.setListing(listing);
        request.setBuyer(buyer);
        request.setRequestedQty(dto.getQuantity());
        request.setCurrentQty(dto.getQuantity());
        request.setProposedTerms(dto.getTerms());
        request.setStatus(RequestStatus.PENDING);
        requestRepository.save(request);

        logHistory(request, buyer, NegotiationAction.REQUESTED, dto.getQuantity(), dto.getTerms());

        notificationService.notify(listing.getSupplier(),
                buyer.getName() + " requested " + dto.getQuantity() + " " + listing.getUnit()
                        + " of " + listing.getTitle());

        return new RequestResponse(request);
    }

    @Transactional(readOnly = true)
    public List<RequestResponse> myRequests(String buyerEmail) {
        User buyer = userRepository.findByEmail(buyerEmail)
                .orElseThrow(() -> new BusinessException("Buyer not found"));
        return requestRepository.findByBuyerIdOrderByCreatedAtDesc(buyer.getId())
                .stream().map(RequestResponse::new).toList();
    }

    @Transactional(readOnly = true)
    public List<RequestResponse> incoming(String supplierEmail) {
        User supplier = userRepository.findByEmail(supplierEmail)
                .orElseThrow(() -> new BusinessException("Supplier not found"));
        return requestRepository.findByListingSupplierIdOrderByCreatedAtDesc(supplier.getId())
                .stream().map(RequestResponse::new).toList();
    }

    @Transactional
    public RequestResponse accept(String supplierEmail, Long requestId) {
        ExchangeRequest request = loadForSupplier(supplierEmail, requestId);
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BusinessException("Only a pending request can be accepted");
        }
        reserve(request, request.getListing().getSupplier());
        notificationService.notify(request.getBuyer(),
                "Your request for " + request.getListing().getTitle()
                        + " was accepted. Please schedule the pickup.");
        return new RequestResponse(request);
    }

    @Transactional
    public RequestResponse acceptCounter(String buyerEmail, Long requestId) {
        ExchangeRequest request = loadForBuyer(buyerEmail, requestId);
        if (request.getStatus() != RequestStatus.COUNTERED) {
            throw new BusinessException("Only a countered request can be accepted by the buyer");
        }
        reserve(request, request.getBuyer());
        notificationService.notify(request.getListing().getSupplier(),
                request.getBuyer().getName() + " accepted your offer for "
                        + request.getListing().getTitle() + ". Please schedule the pickup.");
        return new RequestResponse(request);
    }

    @Transactional
    public RequestResponse cancel(String buyerEmail, Long requestId) {
        ExchangeRequest request = loadForBuyer(buyerEmail, requestId);
        if (request.getStatus() != RequestStatus.PENDING
                && request.getStatus() != RequestStatus.COUNTERED) {
            throw new BusinessException("Only a pending or countered request can be cancelled");
        }
        request.setStatus(RequestStatus.CANCELLED);
        requestRepository.save(request);
        logHistory(request, request.getBuyer(), NegotiationAction.CANCELLED,
                request.getCurrentQty(), null);
        notificationService.notify(request.getListing().getSupplier(),
                request.getBuyer().getName() + " cancelled the request for "
                        + request.getListing().getTitle());
        return new RequestResponse(request);
    }

    @Transactional
    public RequestResponse reject(String supplierEmail, Long requestId) {
        ExchangeRequest request = loadForSupplier(supplierEmail, requestId);
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BusinessException("Only a pending request can be rejected");
        }
        request.setStatus(RequestStatus.REJECTED);
        requestRepository.save(request);
        logHistory(request, request.getListing().getSupplier(), NegotiationAction.REJECTED,
                request.getCurrentQty(), null);
        notificationService.notify(request.getBuyer(),
                "Your request for " + request.getListing().getTitle() + " was rejected");
        return new RequestResponse(request);
    }

    @Transactional
    public RequestResponse counter(String supplierEmail, Long requestId, CounterRequestDto dto) {
        ExchangeRequest request = loadForSupplier(supplierEmail, requestId);
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BusinessException("Only a pending request can be countered");
        }
        if (dto.getQuantity().compareTo(request.getListing().getAvailableQuantity()) > 0) {
            throw new BusinessException("Counter quantity is more than the available quantity");
        }
        request.setCurrentQty(dto.getQuantity());
        request.setProposedTerms(dto.getTerms());
        request.setStatus(RequestStatus.COUNTERED);
        requestRepository.save(request);
        logHistory(request, request.getListing().getSupplier(), NegotiationAction.COUNTERED,
                dto.getQuantity(), dto.getTerms());
        notificationService.notify(request.getBuyer(),
                "The supplier offered " + dto.getQuantity() + " " + request.getListing().getUnit()
                        + " of " + request.getListing().getTitle() + ". Please accept or cancel.");
        return new RequestResponse(request);
    }

    private void reserve(ExchangeRequest request, User actor) {
        // Lock the listing row so two accepts cannot reserve the same stock
        MaterialListing listing = listingRepository
                .findByIdForUpdate(request.getListing().getId())
                .orElseThrow(() -> new BusinessException("Listing not found"));

        if (listing.getStatus() != ListingStatus.ACTIVE) {
            throw new BusinessException("This listing is not open for requests");
        }
        if (request.getCurrentQty().compareTo(listing.getAvailableQuantity()) > 0) {
            throw new BusinessException("Not enough quantity available to accept this request");
        }

        BigDecimal remaining = listing.getAvailableQuantity().subtract(request.getCurrentQty());
        listing.setAvailableQuantity(remaining);
        if (remaining.compareTo(BigDecimal.ZERO) == 0) {
            listing.setStatus(ListingStatus.FULLY_RESERVED);
        }
        listingRepository.save(listing);

        request.setStatus(RequestStatus.ACCEPTED);
        requestRepository.save(request);
        logHistory(request, actor, NegotiationAction.ACCEPTED,
                request.getCurrentQty(), request.getProposedTerms());

        // The accepted deal becomes an Exchange with the quantity locked in
        Exchange exchange = new Exchange();
        exchange.setRequest(request);
        exchange.setAgreedQty(request.getCurrentQty());
        exchange.setStatus(ExchangeStatus.PENDING_SCHEDULE);
        exchangeRepository.save(exchange);
    }

    private ExchangeRequest loadForBuyer(String buyerEmail, Long requestId) {
        User buyer = userRepository.findByEmail(buyerEmail)
                .orElseThrow(() -> new BusinessException("Buyer not found"));
        ExchangeRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException("Request not found"));
        if (!request.getBuyer().getId().equals(buyer.getId())) {
            throw new BusinessException("This is not your request");
        }
        return request;
    }

    private ExchangeRequest loadForSupplier(String supplierEmail, Long requestId) {
        User supplier = userRepository.findByEmail(supplierEmail)
                .orElseThrow(() -> new BusinessException("Supplier not found"));
        ExchangeRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException("Request not found"));
        if (!request.getListing().getSupplier().getId().equals(supplier.getId())) {
            throw new BusinessException("This request is not for your listing");
        }
        return request;
    }

    private void logHistory(ExchangeRequest request, User actor, NegotiationAction action,
                            BigDecimal qty, String terms) {
        RequestNegotiation h = new RequestNegotiation();
        h.setRequest(request);
        h.setActor(actor);
        h.setAction(action);
        h.setQty(qty);
        h.setTerms(terms);
        negotiationRepository.save(h);
    }
}