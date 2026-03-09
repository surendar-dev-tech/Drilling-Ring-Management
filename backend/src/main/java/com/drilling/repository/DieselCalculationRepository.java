package com.drilling.repository;

import com.drilling.entity.DieselCalculation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DieselCalculationRepository extends JpaRepository<DieselCalculation, Long> {
}
