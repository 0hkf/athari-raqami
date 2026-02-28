package com.athari.raqami.repository;

import com.athari.raqami.entity.Role;
import com.athari.raqami.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // Find all teachers in same school
    List<User> findBySchoolNameAndRole(String schoolName, Role role);

    // Search teachers by name or school
    @Query("SELECT u FROM User u WHERE u.role = 'TEACHER' AND " +
            "(LOWER(u.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(u.schoolName) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<User> searchTeachers(@Param("query") String query);

    // Search distinct school names
    @Query("SELECT DISTINCT u.schoolName FROM User u WHERE " +
            "LOWER(u.schoolName) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<String> searchSchools(@Param("query") String query);
}
