package com.drilling.repository;

import com.drilling.entity.MachineMeterEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MachineMeterEntryRepository extends JpaRepository<MachineMeterEntry, Long> {

    @Query("SELECT mme FROM MachineMeterEntry mme WHERE mme.dailyEntry.id = :dailyEntryId ORDER BY mme.machine.id")
    List<MachineMeterEntry> findByDailyEntryId(@Param("dailyEntryId") Long dailyEntryId);
}
