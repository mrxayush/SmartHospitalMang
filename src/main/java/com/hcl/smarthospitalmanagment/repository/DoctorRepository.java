package com.hcl.smarthospitalmanagment.repository;

import com.hcl.smarthospitalmanagment.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor,Long> {
    java.util.List<Doctor> findByAvailableTrue();
    Optional<Doctor> findByUserUsername(String username);
}
