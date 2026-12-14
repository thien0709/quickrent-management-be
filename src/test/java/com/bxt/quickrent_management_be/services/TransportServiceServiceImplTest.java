package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.response.TransportServiceResponse;
import com.bxt.quickrent_management_be.entities.TransportService;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.TransportPackageMapper;
import com.bxt.quickrent_management_be.mappers.TransportPassengerMapper;
import com.bxt.quickrent_management_be.mappers.TransportServiceMapper;
import com.bxt.quickrent_management_be.repositories.TransportPackageRepository;
import com.bxt.quickrent_management_be.repositories.TransportPassengerRepository;
import com.bxt.quickrent_management_be.repositories.TransportServiceRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.impl.NotificationPushService;
import com.bxt.quickrent_management_be.services.impl.TransportServiceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransportServiceServiceImplTest {

    @Mock private TransportServiceRepository transportServiceRepository;
    @Mock private TransportServiceMapper transportServiceMapper;
    @Mock private UserRepository userRepository;
    @Mock private NotificationPushService notificationPushService;
    @Mock private TransportPassengerRepository transportPassengerRepository;
    @Mock private TransportPackageRepository transportPackageRepository;
    @Mock private TransportPackageMapper transportPackageMapper;
    @Mock private TransportPassengerMapper transportPassengerMapper;

    @InjectMocks
    private TransportServiceServiceImpl transportServiceService;

    private User driver;
    private TransportService trip;

    @BeforeEach
    void setUp() {
        driver = new User();
        driver.setId(10L);

        trip = new TransportService();
        trip.setId(1L);
        trip.setDriver(driver);
        trip.setStatus(TransportStatus.PENDING);
    }

    @Test
    void confirmTrip_shouldTransitionPendingToConfirmed_whenDriverAndHasBookings() {
        TransportServiceResponse expected = new TransportServiceResponse();
        expected.setId(1L);
        expected.setStatus(TransportStatus.CONFIRMED.name());

        when(transportServiceRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(transportPassengerRepository.countByTransportServiceId(1L)).thenReturn(1L);
        when(transportServiceRepository.save(trip)).thenReturn(trip);
        when(transportPassengerRepository.findByTransportServiceId(1L)).thenReturn(List.of());
        when(transportPackageRepository.findByTransportServiceId(1L)).thenReturn(List.of());
        when(transportServiceMapper.toResponse(trip)).thenReturn(expected);

        TransportServiceResponse result = transportServiceService.confirmTrip(1L, 10L);

        assertThat(trip.getStatus()).isEqualTo(TransportStatus.CONFIRMED);
        assertThat(result.getStatus()).isEqualTo(TransportStatus.CONFIRMED.name());
        verify(transportServiceRepository).save(trip);
    }

    @Test
    void confirmTrip_shouldThrowInsufficientPermissions_whenNotDriver() {
        when(transportServiceRepository.findById(1L)).thenReturn(Optional.of(trip));

        assertThatThrownBy(() -> transportServiceService.confirmTrip(1L, 99L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);
    }

    @Test
    void confirmTrip_shouldThrowInvalidRequest_whenNoBookings() {
        when(transportServiceRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(transportPassengerRepository.countByTransportServiceId(1L)).thenReturn(0L);
        when(transportPackageRepository.countByTransportServiceId(1L)).thenReturn(0L);

        assertThatThrownBy(() -> transportServiceService.confirmTrip(1L, 10L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);
    }

    @Test
    void startTrip_shouldTransitionConfirmedToInProgress() {
        trip.setStatus(TransportStatus.CONFIRMED);
        TransportServiceResponse expected = new TransportServiceResponse();
        expected.setStatus(TransportStatus.IN_PROGRESS.name());

        when(transportServiceRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(transportServiceRepository.save(trip)).thenReturn(trip);
        when(transportPassengerRepository.findByTransportServiceId(1L)).thenReturn(List.of());
        when(transportPackageRepository.findByTransportServiceId(1L)).thenReturn(List.of());
        when(transportServiceMapper.toResponse(trip)).thenReturn(expected);

        TransportServiceResponse result = transportServiceService.startTrip(1L, 10L);

        assertThat(trip.getStatus()).isEqualTo(TransportStatus.IN_PROGRESS);
        assertThat(result.getStatus()).isEqualTo(TransportStatus.IN_PROGRESS.name());
    }

    @Test
    void completeTrip_shouldTransitionInProgressToCompleted() {
        trip.setStatus(TransportStatus.IN_PROGRESS);
        TransportServiceResponse expected = new TransportServiceResponse();
        expected.setStatus(TransportStatus.COMPLETED.name());

        when(transportServiceRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(transportServiceRepository.save(trip)).thenReturn(trip);
        when(transportPassengerRepository.findByTransportServiceId(1L)).thenReturn(List.of());
        when(transportPackageRepository.findByTransportServiceId(1L)).thenReturn(List.of());
        when(transportServiceMapper.toResponse(trip)).thenReturn(expected);

        TransportServiceResponse result = transportServiceService.completeTrip(1L, 10L);

        assertThat(trip.getStatus()).isEqualTo(TransportStatus.COMPLETED);
        assertThat(result.getStatus()).isEqualTo(TransportStatus.COMPLETED.name());
    }

    @Test
    void cancelTrip_shouldThrowInvalidRequest_whenTripAlreadyCompleted() {
        trip.setStatus(TransportStatus.COMPLETED);
        when(transportServiceRepository.findById(1L)).thenReturn(Optional.of(trip));

        assertThatThrownBy(() -> transportServiceService.cancelTrip(1L, 10L, "Changed mind"))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);
    }

    @Test
    void cancelTrip_shouldTransitionPendingToCancelled() {
        TransportServiceResponse expected = new TransportServiceResponse();
        expected.setStatus(TransportStatus.CANCELLED.name());

        when(transportServiceRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(transportServiceRepository.save(trip)).thenReturn(trip);
        when(transportPassengerRepository.findByTransportServiceId(1L)).thenReturn(List.of());
        when(transportPackageRepository.findByTransportServiceId(1L)).thenReturn(List.of());
        when(transportServiceMapper.toResponse(trip)).thenReturn(expected);

        transportServiceService.cancelTrip(1L, 10L, "Weather");

        assertThat(trip.getStatus()).isEqualTo(TransportStatus.CANCELLED);
        verify(transportServiceRepository).save(any(TransportService.class));
    }
}
