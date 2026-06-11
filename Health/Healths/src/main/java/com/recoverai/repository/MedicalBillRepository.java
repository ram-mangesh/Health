package com.recoverai.repository;

import com.recoverai.entity.MedicalBill;
import com.recoverai.entity.MedicalBill.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalBillRepository extends JpaRepository<MedicalBill, Long> {
    
    List<MedicalBill> findByPatientId(Long patientId);
    
    Optional<MedicalBill> findByBillNumber(String billNumber);
    
    List<MedicalBill> findByPatientIdAndPaymentStatus(Long patientId, PaymentStatus status);
    
    List<MedicalBill> findByPatientIdAndHasPotentialErrors(Long patientId, Boolean hasErrors);
    
    @Query("SELECT SUM(b.balanceDue) FROM MedicalBill b WHERE b.patient.id = :patientId " +
           "AND b.paymentStatus IN ('PENDING', 'PARTIALLY_PAID', 'OVERDUE')")
    BigDecimal getTotalOutstanding(@Param("patientId") Long patientId);
    
    @Query("SELECT b FROM MedicalBill b WHERE b.patient.id = :patientId " +
           "ORDER BY b.billDate DESC")
    List<MedicalBill> findRecentBills(@Param("patientId") Long patientId);
}
