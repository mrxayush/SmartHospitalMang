package com.hcl.smarthospitalmanagment.repository;

import com.hcl.smarthospitalmanagment.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor,Long> {
    java.util.List<Doctor> findByAvailableTrue();
}
