package com.drilling.repository;

import com.drilling.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByCompanyIdOrderByEmployeeName(Long companyId);

    Optional<Employee> findByIdAndCompanyId(Long id, Long companyId);

    boolean existsByCompanyIdAndEmployeeId(Long companyId, String employeeId);

    @Query("SELECT e FROM Employee e WHERE e.company.id = :companyId AND " +
            "(LOWER(e.employeeName) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(e.employeeId) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(e.email) LIKE LOWER(CONCAT('%', :q, '%'))) ORDER BY e.employeeName")
    List<Employee> searchByCompanyId(@Param("companyId") Long companyId, @Param("q") String query);
}
