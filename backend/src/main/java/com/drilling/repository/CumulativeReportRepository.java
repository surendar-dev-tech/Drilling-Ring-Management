package com.drilling.repository;

import com.drilling.entity.CumulativeReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CumulativeReportRepository extends JpaRepository<CumulativeReport, Long> {

    List<CumulativeReport> findByRigIdOrderByReportDateDesc(Long rigId, org.springframework.data.domain.Pageable pageable);

    Optional<CumulativeReport> findFirstByRigIdOrderByReportDateDesc(Long rigId);

    @Query("SELECT cr FROM CumulativeReport cr WHERE cr.rig.id = :rigId AND cr.reportDate < :reportDate ORDER BY cr.reportDate DESC")
    Optional<CumulativeReport> findFirstByRigIdAndReportDateBeforeOrderByReportDateDesc(
            @Param("rigId") Long rigId,
            @Param("reportDate") LocalDate reportDate
    );

    Optional<CumulativeReport> findByRigIdAndReportDate(Long rigId, LocalDate reportDate);

    @Query("SELECT cr FROM CumulativeReport cr WHERE cr.rig.id = :rigId AND cr.reportDate BETWEEN :start AND :end ORDER BY cr.reportDate ASC")
    List<CumulativeReport> findByRigIdAndReportDateBetween(
            @Param("rigId") Long rigId,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );
}
