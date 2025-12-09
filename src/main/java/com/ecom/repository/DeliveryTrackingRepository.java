package com.ecom.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ecom.model.DeliveryTracking;

@Repository
public interface DeliveryTrackingRepository extends JpaRepository<DeliveryTracking, Integer> {

    List<DeliveryTracking> findByOrderIdOrderByUpdatedAtAsc(String orderId);

}
