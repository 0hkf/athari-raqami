package com.athari.raqami.repository;

import com.athari.raqami.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CertificateRepository extends JpaRepository<Certificate, Long> {

    List<Certificate> findByUserId(Long userId);

    List<Certificate> findByUserIdAndIsPublicTrue(Long userId);

    // Find all public certificates in a school
    @Query("SELECT c FROM Certificate c WHERE c.user.schoolName = :schoolName AND c.isPublic = true")
    List<Certificate> findPublicCertificatesBySchool(@Param("schoolName") String schoolName);

    // Find certificates visible to a principal (own school, not private unless
    // teacher is in same school)
    @Query("SELECT c FROM Certificate c WHERE c.user.id = :teacherId AND " +
            "(c.isPublic = true OR c.user.schoolName = :principalSchool)")
    List<Certificate> findCertificatesVisibleToPrincipal(@Param("teacherId") Long teacherId,
            @Param("principalSchool") String principalSchool);
}
