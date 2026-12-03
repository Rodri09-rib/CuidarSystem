package com.rodri.dev.cuidar.repository;

import com.rodri.dev.cuidar.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {

}
