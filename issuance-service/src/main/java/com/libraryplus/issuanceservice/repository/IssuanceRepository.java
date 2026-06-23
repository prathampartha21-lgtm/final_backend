package com.libraryplus.issuanceservice.repository;

import com.libraryplus.issuanceservice.entity.Issuance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IssuanceRepository extends JpaRepository<Issuance, Long> {

    List<Issuance> findByEmail(String email);
}