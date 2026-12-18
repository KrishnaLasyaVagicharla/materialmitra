package com.materialmitra.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiConsumer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.materialmitra.dto.CircularityRow;
import com.materialmitra.entity.Category;
import com.materialmitra.entity.Unit;
import com.materialmitra.exception.BusinessException;
import com.materialmitra.repository.ExchangeRepository;
import com.materialmitra.repository.ExchangeRequestRepository;
import com.materialmitra.repository.HandoverProofRepository;
import com.materialmitra.repository.ListingRepository;

@Service
public class ReportService {

    private final ListingRepository listingRepository;
    private final ExchangeRequestRepository requestRepository;
    private final ExchangeRepository exchangeRepository;
    private final HandoverProofRepository handoverRepository;

    public ReportService(ListingRepository listingRepository,
                         ExchangeRequestRepository requestRepository,
                         ExchangeRepository exchangeRepository,
                         HandoverProofRepository handoverRepository) {
        this.listingRepository = listingRepository;
        this.requestRepository = requestRepository;
        this.exchangeRepository = exchangeRepository;
        this.handoverRepository = handoverRepository;
    }

    @Transactional(readOnly = true)
    public List<CircularityRow> circularity(LocalDate fromDate, LocalDate toDate,
                                            Category categoryFilter) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new BusinessException("The 'from' date must not be after the 'to' date");
        }
        LocalDateTime from = (fromDate == null ? LocalDate.of(2000, 1, 1) : fromDate).atStartOfDay();
        LocalDateTime to = (toDate == null ? LocalDate.now().plusDays(1) : toDate.plusDays(1))
                .atStartOfDay();

        Map<String, CircularityRow> rows = new TreeMap<>();
        merge(rows, listingRepository.sumListed(from, to), CircularityRow::setListedQty);
        merge(rows, requestRepository.sumRequested(from, to), CircularityRow::setRequestedQty);
        merge(rows, exchangeRepository.sumReserved(from, to), CircularityRow::setReservedQty);
        merge(rows, handoverRepository.sumVerified(from, to), CircularityRow::setVerifiedQty);

        return rows.values().stream()
                .filter(r -> categoryFilter == null || r.getCategory() == categoryFilter)
                .toList();
    }

    private void merge(Map<String, CircularityRow> rows, List<Object[]> data,
                       BiConsumer<CircularityRow, BigDecimal> setter) {
        for (Object[] d : data) {
            Category category = (Category) d[0];
            Unit unit = (Unit) d[1];
            BigDecimal total = (BigDecimal) d[2];
            CircularityRow row = rows.computeIfAbsent(category.name() + "|" + unit.name(),
                    k -> new CircularityRow(category, unit));
            setter.accept(row, total);
        }
    }
}