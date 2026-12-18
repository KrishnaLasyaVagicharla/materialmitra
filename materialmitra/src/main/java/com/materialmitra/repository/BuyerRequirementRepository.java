package com.materialmitra.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.materialmitra.entity.BuyerRequirement;
import com.materialmitra.entity.RequirementStatus;

public interface BuyerRequirementRepository extends JpaRepository<BuyerRequirement, Long> {

    List<BuyerRequirement> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);

    List<BuyerRequirement> findByStatusOrderByCreatedAtDesc(RequirementStatus status);
}