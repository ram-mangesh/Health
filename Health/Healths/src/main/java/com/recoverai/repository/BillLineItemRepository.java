package com.recoverai.repository;

import com.recoverai.entity.BillLineItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BillLineItemRepository extends JpaRepository<BillLineItem, Long> {
    
    List<BillLineItem> findByBillId(Long billId);
    
    List<BillLineItem> findByBillIdAndIsPotentiallyIncorrect(Long billId, Boolean isPotentiallyIncorrect);
}
