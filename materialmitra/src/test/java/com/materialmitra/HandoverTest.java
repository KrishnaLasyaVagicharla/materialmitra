package com.materialmitra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.materialmitra.dto.CreateListingRequest;
import com.materialmitra.dto.CreateRequestDto;
import com.materialmitra.dto.HandoverResponse;
import com.materialmitra.dto.ListingResponse;
import com.materialmitra.dto.RegisterRequest;
import com.materialmitra.dto.RequestResponse;
import com.materialmitra.entity.Category;
import com.materialmitra.entity.ConditionGrade;
import com.materialmitra.entity.ExchangeStatus;
import com.materialmitra.entity.Role;
import com.materialmitra.entity.Unit;
import com.materialmitra.exception.BusinessException;
import com.materialmitra.repository.ExchangeRepository;
import com.materialmitra.service.AuthService;
import com.materialmitra.service.ExchangeService;
import com.materialmitra.service.ListingService;
import com.materialmitra.service.RequestService;

@SpringBootTest
@Transactional
class HandoverTest {

    @Autowired private AuthService authService;
    @Autowired private ListingService listingService;
    @Autowired private RequestService requestService;
    @Autowired private ExchangeService exchangeService;
    @Autowired private ExchangeRepository exchangeRepository;

    private void register(String email, Role role) {
        RegisterRequest r = new RegisterRequest();
        r.setName(email);
        r.setEmail(email);
        r.setPassword("Password123");
        r.setRole(role);
        authService.register(r);
    }

    // Creates a listing of 100 kg, a request for 50, accepts it, schedules it. Returns the exchange id.
    private Long scheduledExchange(String sup, String buy) {
        register(sup, Role.SUPPLIER);
        register(buy, Role.BUYER);

        CreateListingRequest c = new CreateListingRequest();
        c.setCategory(Category.WOOD);
        c.setTitle("Handover test wood");
        c.setQuantity(new BigDecimal(100));
        c.setUnit(Unit.KG);
        c.setConditionGrade(ConditionGrade.GOOD);
        c.setLocation("Guntur");
        ListingResponse l = listingService.create(sup, c);

        CreateRequestDto d = new CreateRequestDto();
        d.setListingId(l.getId());
        d.setQuantity(new BigDecimal(50));
        RequestResponse r = requestService.create(buy, d);
        requestService.accept(sup, r.getId());

        Long exchangeId = exchangeRepository.findByRequestId(r.getId()).orElseThrow().getId();
        exchangeService.schedule(buy, exchangeId, LocalDateTime.now().plusDays(2));
        return exchangeId;
    }

    @Test
    void matchingQuantitiesGiveVerified() {
        Long id = scheduledExchange("h-sup1@test.com", "h-buy1@test.com");

        HandoverResponse first = exchangeService.confirmHandover("h-sup1@test.com", id, new BigDecimal(50));
        assertEquals(ExchangeStatus.SCHEDULED, first.getExchangeStatus());

        HandoverResponse second = exchangeService.confirmHandover("h-buy1@test.com", id, new BigDecimal(50));
        assertEquals(ExchangeStatus.VERIFIED, second.getExchangeStatus());
        assertEquals(0, new BigDecimal(50).compareTo(second.getVerifiedQty()));
    }

    @Test
    void differentQuantitiesGiveDisputed() {
        Long id = scheduledExchange("h-sup2@test.com", "h-buy2@test.com");

        exchangeService.confirmHandover("h-sup2@test.com", id, new BigDecimal(50));
        HandoverResponse result = exchangeService.confirmHandover("h-buy2@test.com", id, new BigDecimal(45));

        assertEquals(ExchangeStatus.DISPUTED, result.getExchangeStatus());
        assertNull(result.getVerifiedQty());
    }

    @Test
    void cannotConfirmTwiceOrAboveAgreedQuantity() {
        Long id = scheduledExchange("h-sup3@test.com", "h-buy3@test.com");

        assertThrows(BusinessException.class,
                () -> exchangeService.confirmHandover("h-sup3@test.com", id, new BigDecimal(80)));

        exchangeService.confirmHandover("h-sup3@test.com", id, new BigDecimal(50));
        assertThrows(BusinessException.class,
                () -> exchangeService.confirmHandover("h-sup3@test.com", id, new BigDecimal(50)));
    }
}