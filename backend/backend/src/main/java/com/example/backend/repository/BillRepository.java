package com.example.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.model.Bill;

public interface BillRepository extends JpaRepository<Bill, Long> {
}
