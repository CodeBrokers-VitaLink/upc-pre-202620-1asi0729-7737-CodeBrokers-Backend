package com.vitalink.platform.care.infrastructure.persistence.jpa;

import com.vitalink.platform.care.domain.model.aggregates.Patient;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientRepository extends JpaRepository<Patient, String> {
  // Use the same row lock without Hibernate generating FOR UPDATE OF <alias>,
  // which fails on TiDB versions that interpret the alias as a table name.
  // Callers must keep this read inside their existing write transaction.
  @Query(value = "SELECT * FROM patients WHERE id = :id FOR UPDATE", nativeQuery = true)
  Optional<Patient> findForUpdate(@Param("id") String id);
}
