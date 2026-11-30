package org.example.hrms.repository;

import org.example.hrms.enums.Role;
import org.example.hrms.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    @Query("SELECT u FROM User u WHERE " +
           "(:search IS NULL OR :search = '' OR " +
           " LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(u.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(u.employeeCode) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(u.designation) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:department IS NULL OR :department = '' OR u.department = :department) AND " +
           "(:role IS NULL OR u.role = :role) AND " +
           "(:active IS NULL OR u.active = :active)")
    Page<User> searchEmployees(
            @Param("search") String search,
            @Param("department") String department,
            @Param("role") Role role,
            @Param("active") Boolean active,
            Pageable pageable
    );

    @Query("SELECT DISTINCT u.department FROM User u WHERE u.department IS NOT NULL AND u.department <> ''")
    List<String> findDistinctDepartments();

    List<User> findByDepartmentIgnoreCase(String department);

    List<User> findByManager(User manager);

    List<User> findByManager_Id(Long managerId);

    List<User> findByRole(Role role);
}
