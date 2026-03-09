package com.drilling.repository;

import com.drilling.entity.Rig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RigRepository extends JpaRepository<Rig, Long> {

    java.util.List<Rig> findByCompanyId(Long companyId);

    Optional<Rig> findByIdAndCompanyId(Long id, Long companyId);

    Optional<Rig> findByCompanyIdAndRigNumber(Long companyId, String rigNumber);

    boolean existsByCompanyIdAndRigNumber(Long companyId, String rigNumber);
}
