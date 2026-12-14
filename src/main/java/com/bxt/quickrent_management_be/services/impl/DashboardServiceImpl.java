package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.enums.ItemAvailability;
import com.bxt.quickrent_management_be.dto.enums.PaymentStatus;
import com.bxt.quickrent_management_be.dto.enums.RentalStatus;
import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.repositories.ItemRepository;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.repositories.RentalTransactionRepository;
import com.bxt.quickrent_management_be.repositories.TransportServiceRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final RentalRequestRepository rentalRequestRepository;
    private final RentalTransactionRepository rentalTransactionRepository;
    private final TransportServiceRepository transportServiceRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    @Override
    public Map<String, Long> getSummaryCounts() {
        Map<String, Long> summary = new LinkedHashMap<>();
        summary.put("totalUsers", userRepository.countByDeletedAtIsNull());
        summary.put("totalItems", itemRepository.countByDeletedAtIsNull());
        summary.put("totalOrders", rentalRequestRepository.count());
        summary.put("totalTransports", transportServiceRepository.count());
        return summary;
    }

    @Override
    public Map<String, Long> getRentalStatusStats() {
        Map<String, Long> stats = new LinkedHashMap<>();
        for (RentalStatus status : RentalStatus.values()) {
            Long count = rentalRequestRepository.countByStatus(status);
            stats.put(status.name(), count != null ? count : 0L);
        }
        return stats;
    }

    @Override
    public Map<String, Long> getPaymentStatusStats() {
        Map<String, Long> stats = new LinkedHashMap<>();
        for (PaymentStatus status : PaymentStatus.values()) {
            Long count = rentalTransactionRepository.countByPaymentStatus(status);
            stats.put(status.name(), count != null ? count : 0L);
        }
        return stats;
    }

    @Override
    public Map<String, Long> getTransportStatusStats() {
        Map<String, Long> stats = new LinkedHashMap<>();
        for (TransportStatus status : TransportStatus.values()) {
            Long count = transportServiceRepository.countByStatus(status);
            stats.put(status.name(), count != null ? count : 0L);
        }
        return stats;
    }

    @Override
    public Map<String, Long> getItemAvailabilityStats() {
        Map<String, Long> stats = new LinkedHashMap<>();
        for (ItemAvailability availability : ItemAvailability.values()) {
            Long count = itemRepository.countByAvailabilityStatusAndDeletedAtIsNull(availability);
            stats.put(availability.name(), count != null ? count : 0L);
        }
        return stats;
    }

    @Override
    public Map<String, Object> getRevenueStats() {
        Map<String, Object> result = new LinkedHashMap<>();
        ZoneId zone = ZoneId.systemDefault();
        LocalDate now = LocalDate.now(zone);
        YearMonth startYm = YearMonth.from(now.minusMonths(5));
        YearMonth endYm = YearMonth.from(now);

        Instant rangeStart = startYm.atDay(1).atStartOfDay(zone).toInstant();
        Instant rangeEnd = endYm.atEndOfMonth().atTime(23, 59, 59).atZone(zone).toInstant();

        Map<YearMonth, Double> rentalByMonth = toYearMonthMap(
                rentalTransactionRepository.sumMonthlyPaidRevenue(rangeStart, rangeEnd));
        Map<YearMonth, Double> transportByMonth = toYearMonthMap(
                transportServiceRepository.sumMonthlyCompletedDeliveryFee(rangeStart, rangeEnd));

        List<String> labels = new ArrayList<>();
        List<Double> rentalRevenue = new ArrayList<>();
        List<Double> transportRevenue = new ArrayList<>();

        for (int i = 5; i >= 0; i--) {
            YearMonth ym = YearMonth.from(now.minusMonths(i));
            labels.add("Tháng " + ym.getMonthValue());
            rentalRevenue.add(rentalByMonth.getOrDefault(ym, 0.0) / 1000.0);
            transportRevenue.add(transportByMonth.getOrDefault(ym, 0.0) / 1000.0);
        }

        result.put("labels", labels);
        result.put("rentalRevenue", rentalRevenue);
        result.put("transportRevenue", transportRevenue);
        result.put("success", true);
        return result;
    }

    private Map<YearMonth, Double> toYearMonthMap(List<Object[]> rows) {
        Map<YearMonth, Double> map = new HashMap<>();
        if (rows == null) {
            return map;
        }
        for (Object[] row : rows) {
            if (row != null && row.length >= 3 && row[0] != null && row[1] != null && row[2] != null) {
                int year = ((Number) row[0]).intValue();
                int month = ((Number) row[1]).intValue();
                double amount = ((Number) row[2]).doubleValue();
                map.put(YearMonth.of(year, month), amount);
            }
        }
        return map;
    }
}
