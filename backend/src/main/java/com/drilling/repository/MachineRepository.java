package com.drilling.repository;

import com.drilling.entity.Machine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MachineRepository extends JpaRepository<Machine, Long> {

    List<Machine> findByRigId(Long rigId);

    List<Machine> findByRig_Company_Id(Long companyId);
}
