package com.hcl.smarthospitalmanagment.repository;

import com.hcl.smarthospitalmanagment.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient,Long> {

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);
}
