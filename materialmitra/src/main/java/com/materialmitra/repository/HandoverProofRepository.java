package com.materialmitra.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.materialmitra.entity.HandoverProof;

public interface HandoverProofRepository extends JpaRepository<HandoverProof, Long> {

    Optional<HandoverProof> findByExchangeId(Long exchangeId);

    @Query("select e.request.listing.category, e.request.listing.unit, sum(p.verifiedQty) "
         + "from HandoverProof p join p.exchange e "
         + "where e.status = com.materialmitra.entity.ExchangeStatus.VERIFIED "
         + "and p.confirmedAt >= :from and p.confirmedAt < :to "
         + "group by e.request.listing.category, e.request.listing.unit")
    List<Object[]> sumVerified(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}