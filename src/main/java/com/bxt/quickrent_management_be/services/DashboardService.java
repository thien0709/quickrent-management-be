package com.bxt.quickrent_management_be.services;

import java.util.Map;

public interface DashboardService {
    Map<String, Long> getSummaryCounts();
    Map<String, Long> getRentalStatusStats();
    Map<String, Long> getPaymentStatusStats();
    Map<String, Long> getTransportStatusStats();
    Map<String, Long> getItemAvailabilityStats();
    Map<String, Object> getRevenueStats();
}
