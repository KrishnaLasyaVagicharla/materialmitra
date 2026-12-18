package com.materialmitra.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.materialmitra.dto.CreateListingRequest;
import com.materialmitra.dto.ListingResponse;
import com.materialmitra.entity.Category;
import com.materialmitra.entity.ConditionGrade;
import com.materialmitra.entity.ListingStatus;
import com.materialmitra.entity.MaterialListing;
import com.materialmitra.entity.User;
import com.materialmitra.exception.BusinessException;
import com.materialmitra.repository.ListingRepository;
import com.materialmitra.repository.ListingSpecifications;
import com.materialmitra.repository.UserRepository;

@Service
public class ListingService {

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;

    public ListingService(ListingRepository listingRepository, UserRepository userRepository) {
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ListingResponse create(String supplierEmail, CreateListingRequest request) {
        User supplier = userRepository.findByEmail(supplierEmail)
                .orElseThrow(() -> new BusinessException("Supplier not found"));

        MaterialListing listing = new MaterialListing();
        listing.setSupplier(supplier);
        listing.setCategory(request.getCategory());
        listing.setTitle(request.getTitle().trim());
        listing.setDescription(request.getDescription());
        listing.setComposition(request.getComposition());
        listing.setDimensions(request.getDimensions());
        listing.setTotalQuantity(request.getQuantity());
        listing.setAvailableQuantity(request.getQuantity());
        listing.setUnit(request.getUnit());
        listing.setConditionGrade(request.getConditionGrade());
        listing.setLocation(request.getLocation().trim());
        listing.setPickupTerms(request.getPickupTerms());
        listing.setStatus(ListingStatus.ACTIVE);

        return new ListingResponse(listingRepository.save(listing));
    }

    @Transactional(readOnly = true)
    public Page<ListingResponse> search(String keyword, Category category,
                                        ConditionGrade conditionGrade, String location,
                                        int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("createdAt").descending());

        return listingRepository
                .findAll(ListingSpecifications.search(keyword, category, conditionGrade, location), pageable)
                .map(ListingResponse::new);
    }

    @Transactional(readOnly = true)
    public List<ListingResponse> mine(String supplierEmail) {
        User supplier = userRepository.findByEmail(supplierEmail)
                .orElseThrow(() -> new BusinessException("Supplier not found"));
        return listingRepository.findBySupplierIdOrderByCreatedAtDesc(supplier.getId())
                .stream().map(ListingResponse::new).toList();
    }

    @Transactional(readOnly = true)
    public ListingResponse getOne(Long id) {
        MaterialListing listing = listingRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Listing not found"));
        if (listing.getStatus() == ListingStatus.REMOVED) {
            throw new BusinessException("Listing not found");
        }
        return new ListingResponse(listing);
    }
}