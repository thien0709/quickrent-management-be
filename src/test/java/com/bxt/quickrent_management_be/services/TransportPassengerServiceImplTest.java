package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.request.TransportPassengerRequest;
import com.bxt.quickrent_management_be.dto.response.TransportPassengerResponse;
import com.bxt.quickrent_management_be.entities.TransportPassenger;
import com.bxt.quickrent_management_be.entities.TransportService;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.TransportPassengerMapper;
import com.bxt.quickrent_management_be.mappers.TransportServiceMapper;
import com.bxt.quickrent_management_be.repositories.TransportPassengerRepository;
import com.bxt.quickrent_management_be.repositories.TransportServiceRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.impl.NotificationPushService;
import com.bxt.quickrent_management_be.services.impl.TransportPassengerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransportPassengerServiceImplTest {

    @Mock private TransportPassengerRepository transportPassengerRepository;
    @Mock private TransportServiceRepository transportServiceRepository;
    @Mock private UserRepository userRepository;
    @Mock private TransportPassengerMapper transportPassengerMapper;
    @Mock private TransportServiceMapper transportServiceMapper;
    @Mock private NotificationPushService notificationPushService;

    @InjectMocks
    private TransportPassengerServiceImpl passengerService;

    private User driver;
    private User passengerUser;
    private TransportService trip;
    private TransportPassengerRequest request;

    @BeforeEach
    void setUp() {
        driver = new User();
        driver.setId(10L);

        passengerUser = new User();
        passengerUser.setId(20L);

        trip = new TransportService();
        trip.setId(1L);
        trip.setDriver(driver);
        trip.setStatus(TransportStatus.PENDING);
        trip.setAvailableSeat(3L);

        request = new TransportPassengerRequest();
        request.setTransportServiceId(1L);
        request.setUserId(20L);
    }

    @Test
    void bookRide_shouldAttachForeignKeysAndCreatedAt_whenTripIsPending() {
        TransportPassenger mapped = new TransportPassenger();
        TransportPassengerResponse expected = new TransportPassengerResponse();
        expected.setId(100L);

        when(transportServiceRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(transportPassengerRepository.countByTransportServiceId(1L)).thenReturn(0L);
        when(transportPassengerRepository.existsByTransportServiceIdAndUserId(1L, 20L)).thenReturn(false);
        when(userRepository.findById(20L)).thenReturn(Optional.of(passengerUser));
        when(transportPassengerMapper.toEntity(request)).thenReturn(mapped);
        when(transportPassengerRepository.save(any(TransportPassenger.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transportPassengerMapper.toResponse(any(TransportPassenger.class))).thenReturn(expected);

        TransportPassengerResponse result = passengerService.bookRide(request);

        ArgumentCaptor<TransportPassenger> captor = ArgumentCaptor.forClass(TransportPassenger.class);
        verify(transportPassengerRepository).save(captor.capture());
        TransportPassenger saved = captor.getValue();

        assertThat(result.getId()).isEqualTo(100L);
        assertThat(saved.getTransportService()).isSameAs(trip);
        assertThat(saved.getUser()).isSameAs(passengerUser);
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void bookRide_shouldThrowInvalidRequest_whenTripNotPending() {
        trip.setStatus(TransportStatus.IN_PROGRESS);
        when(transportServiceRepository.findById(1L)).thenReturn(Optional.of(trip));

        assertThatThrownBy(() -> passengerService.bookRide(request))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);
    }

    @Test
    void cancelBooking_shouldThrowInvalidRequest_whenTripCompleted() {
        trip.setStatus(TransportStatus.COMPLETED);
        TransportPassenger booking = new TransportPassenger();
        booking.setId(5L);
        booking.setUser(passengerUser);
        booking.setTransportService(trip);

        when(transportPassengerRepository.findById(5L)).thenReturn(Optional.of(booking));
        when(transportServiceRepository.findById(1L)).thenReturn(Optional.of(trip));

        assertThatThrownBy(() -> passengerService.cancelBooking(5L, 20L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);
    }

    @Test
    void cancelBooking_shouldThrowInsufficientPermissions_whenNotOwner() {
        TransportPassenger booking = new TransportPassenger();
        booking.setId(5L);
        booking.setUser(passengerUser);
        booking.setTransportService(trip);

        when(transportPassengerRepository.findById(5L)).thenReturn(Optional.of(booking));

        assertThatThrownBy(() -> passengerService.cancelBooking(5L, 999L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);
    }
}
