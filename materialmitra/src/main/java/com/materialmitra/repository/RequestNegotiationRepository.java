package com.materialmitra.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.materialmitra.entity.RequestNegotiation;

public interface RequestNegotiationRepository extends JpaRepository<RequestNegotiation, Long> {

    List<RequestNegotiation> findByRequestIdOrderByCreatedAtAsc(Long requestId);
}