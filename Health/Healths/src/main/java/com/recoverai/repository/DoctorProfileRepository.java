package com.recoverai.repository;

import com.recoverai.entity.DoctorProfile;
import com.recoverai.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, Long> {
    Optional<DoctorProfile> findByUser(User user);
    Optional<DoctorProfile> findByUserId(Long userId);
    Optional<DoctorProfile> findByLicenseNumber(String licenseNumber);
    List<DoctorProfile> findBySpecialization(String specialization);
}
