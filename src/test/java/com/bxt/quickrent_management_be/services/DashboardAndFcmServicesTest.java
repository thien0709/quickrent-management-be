package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.common.events.NotificationPushEvent;
import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.entities.Notification;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.entities.UserFcmToken;
import com.bxt.quickrent_management_be.repositories.ItemRepository;
import com.bxt.quickrent_management_be.repositories.NotificationRepository;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.repositories.RentalTransactionRepository;
import com.bxt.quickrent_management_be.repositories.TransportServiceRepository;
import com.bxt.quickrent_management_be.repositories.UserFcmTokenRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.impl.DashboardServiceImpl;
import com.bxt.quickrent_management_be.services.impl.FcmTokenServiceImpl;
import com.bxt.quickrent_management_be.services.impl.NotificationPushServiceImpl;
import com.google.firebase.messaging.BatchResponse;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.MessagingErrorCode;
import com.google.firebase.messaging.MulticastMessage;
import com.google.firebase.messaging.SendResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardAndFcmServicesTest {

    @Mock private RentalRequestRepository rentalRequestRepository;
    @Mock private RentalTransactionRepository rentalTransactionRepository;
    @Mock private TransportServiceRepository transportServiceRepository;
    @Mock private ItemRepository itemRepository;
    @Mock private UserRepository userRepository;
    @Mock private UserFcmTokenRepository tokenRepository;
    @Mock private NotificationRepository notificationRepository;
    @Mock private ObjectProvider<FirebaseMessaging> firebaseMessagingProvider;
    @Mock private ApplicationEventPublisher eventPublisher;

    @Test
    void dashboardService_shouldUseGroupedMonthlyQueriesAndSoftDeleteCounts() {
        DashboardServiceImpl dashboardService = new DashboardServiceImpl(
                rentalRequestRepository, rentalTransactionRepository,
                transportServiceRepository, itemRepository, userRepository);

        when(userRepository.countByDeletedAtIsNull()).thenReturn(15L);
        when(itemRepository.countByDeletedAtIsNull()).thenReturn(42L);
        when(rentalRequestRepository.count()).thenReturn(10L);
        when(transportServiceRepository.count()).thenReturn(5L);

        Map<String, Long> summary = dashboardService.getSummaryCounts();
        assertThat(summary).containsEntry("totalUsers", 15L).containsEntry("totalItems", 42L);

        LocalDate now = LocalDate.now();
        List<Object[]> rentalRows = List.<Object[]>of(new Object[]{now.getYear(), now.getMonthValue(), 500_000.0});
        List<Object[]> transportRows = List.<Object[]>of(new Object[]{now.getYear(), now.getMonthValue(), 120_000.0});

        when(rentalTransactionRepository.sumMonthlyPaidRevenue(any(Instant.class), any(Instant.class)))
                .thenReturn(rentalRows);
        when(transportServiceRepository.sumMonthlyCompletedDeliveryFee(any(Instant.class), any(Instant.class)))
                .thenReturn(transportRows);

        Map<String, Object> revenue = dashboardService.getRevenueStats();

        assertThat(revenue.get("success")).isEqualTo(true);
        @SuppressWarnings("unchecked")
        List<Double> rentalList = (List<Double>) revenue.get("rentalRevenue");
        assertThat(rentalList).hasSize(6);
        assertThat(rentalList.get(5)).isEqualTo(500.0);

        verify(rentalTransactionRepository, times(1)).sumMonthlyPaidRevenue(any(), any());
        verify(transportServiceRepository, times(1)).sumMonthlyCompletedDeliveryFee(any(), any());
        verify(rentalTransactionRepository, never()).sumAmountByDateRange(any(), any());
    }

    @Test
    void notificationPushService_shouldPublishEventAndBatchDeleteUnregisteredTokens() throws Exception {
        NotificationPushService pushService = new NotificationPushServiceImpl(
                firebaseMessagingProvider, tokenRepository, notificationRepository, userRepository, eventPublisher);

        User user = new User();
        user.setId(10L);
        when(userRepository.getReferenceById(10L)).thenReturn(user);

        pushService.notifyUser(10L, NotificationType.RENTAL_UPDATE, "Title", "Body", "TRANSACTION", 99L);

        verify(notificationRepository).save(any(Notification.class));
        verify(eventPublisher).publishEvent(any(NotificationPushEvent.class));
        verify(firebaseMessagingProvider, never()).getIfAvailable();

        // Now test async dispatch with 2 invalid tokens -> single batch delete
        FirebaseMessaging fcm = mock(FirebaseMessaging.class);
        when(firebaseMessagingProvider.getIfAvailable()).thenReturn(fcm);

        UserFcmToken t1 = new UserFcmToken();
        t1.setFcmToken("bad-1");
        UserFcmToken t2 = new UserFcmToken();
        t2.setFcmToken("good-1");
        UserFcmToken t3 = new UserFcmToken();
        t3.setFcmToken("bad-2");
        when(tokenRepository.findAllByUserId(10L)).thenReturn(List.of(t1, t2, t3));

        SendResponse rBad1 = mock(SendResponse.class);
        SendResponse rGood = mock(SendResponse.class);
        SendResponse rBad2 = mock(SendResponse.class);
        FirebaseMessagingException unregisteredEx = mock(FirebaseMessagingException.class);
        when(unregisteredEx.getMessagingErrorCode()).thenReturn(MessagingErrorCode.UNREGISTERED);

        when(rBad1.isSuccessful()).thenReturn(false);
        when(rBad1.getException()).thenReturn(unregisteredEx);
        when(rGood.isSuccessful()).thenReturn(true);
        when(rBad2.isSuccessful()).thenReturn(false);
        when(rBad2.getException()).thenReturn(unregisteredEx);

        BatchResponse batchResp = mock(BatchResponse.class);
        when(batchResp.getResponses()).thenReturn(List.of(rBad1, rGood, rBad2));
        when(batchResp.getSuccessCount()).thenReturn(1);
        when(batchResp.getFailureCount()).thenReturn(2);
        when(fcm.sendEachForMulticast(any(MulticastMessage.class))).thenReturn(batchResp);

        pushService.dispatchFcmPush(new NotificationPushEvent(
                10L, NotificationType.RENTAL_UPDATE, "Title", "Body", "TRANSACTION", 99L));

        verify(tokenRepository, times(1)).deleteByUserIdAndFcmTokenIn(eq(10L), eq(List.of("bad-1", "bad-2")));
    }

    @Test
    void fcmTokenService_shouldRegisterAndUnregisterTokens() {
        FcmTokenServiceImpl service = new FcmTokenServiceImpl(tokenRepository, userRepository);
        User user = new User();
        user.setId(10L);
        when(userRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(user));
        when(tokenRepository.findByUserAndFcmToken(user, "tok-1")).thenReturn(Optional.empty());

        service.registerToken(10L, "tok-1", "Pixel");
        verify(tokenRepository).save(any(UserFcmToken.class));

        UserFcmToken saved = new UserFcmToken();
        saved.setFcmToken("tok-1");
        when(tokenRepository.findByUserAndFcmToken(user, "tok-1")).thenReturn(Optional.of(saved));
        service.unregisterToken(10L, "tok-1");
        verify(tokenRepository).delete(saved);
    }
}
