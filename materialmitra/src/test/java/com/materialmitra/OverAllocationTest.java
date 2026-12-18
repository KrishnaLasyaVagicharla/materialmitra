package com.materialmitra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.materialmitra.dto.CreateListingRequest;
import com.materialmitra.dto.CreateRequestDto;
import com.materialmitra.dto.ListingResponse;
import com.materialmitra.dto.RegisterRequest;
import com.materialmitra.dto.RequestResponse;
import com.materialmitra.entity.Category;
import com.materialmitra.entity.ConditionGrade;
import com.materialmitra.entity.Role;
import com.materialmitra.entity.Unit;
import com.materialmitra.exception.BusinessException;
import com.materialmitra.repository.ListingRepository;
import com.materialmitra.service.AuthService;
import com.materialmitra.service.ListingService;
import com.materialmitra.service.RequestService;

@SpringBootTest
@Transactional
class OverAllocationTest {

    @Autowired private AuthService authService;
    @Autowired private ListingService listingService;
    @Autowired private RequestService requestService;
    @Autowired private ListingRepository listingRepository;

    private void register(String email, Role role) {
        RegisterRequest r = new RegisterRequest();
        r.setName(email);
        r.setEmail(email);
        r.setPassword("Password123");
        r.setRole(role);
        authService.register(r);
    }

    private ListingResponse listing(String supplierEmail, int qty) {
        CreateListingRequest c = new CreateListingRequest();
        c.setCategory(Category.WOOD);
        c.setTitle("Test wood");
        c.setQuantity(new BigDecimal(qty));
        c.setUnit(Unit.KG);
        c.setConditionGrade(ConditionGrade.GOOD);
        c.setLocation("Guntur");
        return listingService.create(supplierEmail, c);
    }

    private CreateRequestDto ask(Long listingId, int qty) {
        CreateRequestDto d = new CreateRequestDto();
        d.setListingId(listingId);
        d.setQuantity(new BigDecimal(qty));
        return d;
    }

    @Test
    void cannotRequestMoreThanAvailable() {
        register("t-sup1@test.com", Role.SUPPLIER);
        register("t-buy1@test.com", Role.BUYER);
        ListingResponse l = listing("t-sup1@test.com", 100);

        assertThrows(BusinessException.class,
                () -> requestService.create("t-buy1@test.com", ask(l.getId(), 150)));
    }

    @Test
    void acceptedStockCannotBeOversold() {
        register("t-sup2@test.com", Role.SUPPLIER);
        register("t-buy2@test.com", Role.BUYER);
        register("t-buy3@test.com", Role.BUYER);
        ListingResponse l = listing("t-sup2@test.com", 100);

        // Two buyers each ask for 60 while 100 is available (both are allowed to ask)
        RequestResponse r1 = requestService.create("t-buy2@test.com", ask(l.getId(), 60));
        RequestResponse r2 = requestService.create("t-buy3@test.com", ask(l.getId(), 60));

        // The first accept reserves 60 and leaves 40
        requestService.accept("t-sup2@test.com", r1.getId());
        assertEquals(0, new BigDecimal("40").compareTo(
                listingRepository.findById(l.getId()).orElseThrow().getAvailableQuantity()));

        // The second accept must fail because only 40 is left
        assertThrows(BusinessException.class,
                () -> requestService.accept("t-sup2@test.com", r2.getId()));

        // Available stock is unchanged at 40
        assertEquals(0, new BigDecimal("40").compareTo(
                listingRepository.findById(l.getId()).orElseThrow().getAvailableQuantity()));
    }
}