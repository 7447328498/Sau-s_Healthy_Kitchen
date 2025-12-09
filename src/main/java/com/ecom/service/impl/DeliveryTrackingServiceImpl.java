package com.ecom.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecom.model.DeliveryTracking;
import com.ecom.repository.DeliveryTrackingRepository;
import com.ecom.service.DeliveryTrackingService;

@Service
public class DeliveryTrackingServiceImpl implements DeliveryTrackingService {

    @Autowired
    private DeliveryTrackingRepository trackingRepo;

    @Override
    public DeliveryTracking addTracking(String orderId, String status) {
        DeliveryTracking tracking = new DeliveryTracking(orderId, status);
        tracking.setUpdatedAt(LocalDateTime.now());
        return trackingRepo.save(tracking);
    }

    @Override
    public List<DeliveryTracking> getTrackingHistory(String orderId) {
        return trackingRepo.findByOrderIdOrderByUpdatedAtAsc(orderId);
    }
}
