package com.ecom.service;

import java.util.List;
import com.ecom.model.DeliveryTracking;

public interface DeliveryTrackingService {

    DeliveryTracking addTracking(String orderId, String status);

    List<DeliveryTracking> getTrackingHistory(String orderId);
}
