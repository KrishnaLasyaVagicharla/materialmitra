package com.materialmitra.repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.materialmitra.entity.Category;
import com.materialmitra.entity.ConditionGrade;
import com.materialmitra.entity.ListingStatus;
import com.materialmitra.entity.MaterialListing;

import jakarta.persistence.criteria.Predicate;

public class ListingSpecifications {

    private ListingSpecifications() {
    }

    public static Specification<MaterialListing> search(String keyword,
                                                        Category category,
                                                        ConditionGrade conditionGrade,
                                                        String location) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Always: only active listings that still have stock
            predicates.add(cb.equal(root.get("status"), ListingStatus.ACTIVE));
            predicates.add(cb.greaterThan(root.get("availableQuantity"), BigDecimal.ZERO));

            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), like),
                        cb.like(cb.lower(root.get("description")), like)));
            }
            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (conditionGrade != null) {
                predicates.add(cb.equal(root.get("conditionGrade"), conditionGrade));
            }
            if (location != null && !location.isBlank()) {
                String like = "%" + location.trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("location")), like));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}