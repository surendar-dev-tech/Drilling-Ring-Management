package com.drilling.repository;

import com.drilling.entity.DailyEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyEntryRepository extends JpaRepository<DailyEntry, Long> {

    List<DailyEntry> findByRigIdOrderByDateDesc(Long rigId, org.springframework.data.domain.Pageable pageable);

    Optional<DailyEntry> findTopByRigIdOrderByDateDesc(Long rigId);

    Optional<DailyEntry> findByRigIdAndDate(Long rigId, LocalDate date);

    Optional<DailyEntry> findTopByRigIdAndDateBeforeOrderByDateDesc(Long rigId, LocalDate date);

    List<DailyEntry> findByDateBetweenOrderByDateDesc(LocalDate start, LocalDate end);

    List<DailyEntry> findByRigIdAndDateBetweenOrderByDateAsc(Long rigId, LocalDate start, LocalDate end);

    @Query("SELECT de FROM DailyEntry de WHERE de.date = :date")
    List<DailyEntry> findAllByDate(@Param("date") LocalDate date);

    @Query("SELECT de FROM DailyEntry de WHERE de.date BETWEEN :start AND :end ORDER BY de.date DESC")
    List<DailyEntry> findAllByDateRange(@Param("start") LocalDate start, @Param("end") LocalDate end);

    List<DailyEntry> findAllByOrderByDateDesc();

    List<DailyEntry> findByRig_Company_IdOrderByDateDesc(Long companyId, org.springframework.data.domain.Pageable pageable);

    List<DailyEntry> findByRig_Company_IdAndDate(Long companyId, LocalDate date);

    List<DailyEntry> findByRig_Company_IdAndDateBetweenOrderByDateDesc(Long companyId, LocalDate start, LocalDate end);
}
