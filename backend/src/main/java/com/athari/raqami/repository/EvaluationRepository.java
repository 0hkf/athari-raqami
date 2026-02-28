package com.athari.raqami.repository;

import com.athari.raqami.entity.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {

    List<Evaluation> findByCertificateId(Long certificateId);

    Optional<Evaluation> findByCertificateIdAndPrincipalId(Long certificateId, Long principalId);

    boolean existsByCertificateIdAndPrincipalId(Long certificateId, Long principalId);
}
