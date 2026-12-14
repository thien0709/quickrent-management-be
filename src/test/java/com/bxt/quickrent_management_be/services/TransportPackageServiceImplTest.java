package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.request.TransportPackageRequest;
import com.bxt.quickrent_management_be.dto.response.TransportPackageResponse;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.TransportPackage;
import com.bxt.quickrent_management_be.entities.TransportService;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.TransportPackageMapper;
import com.bxt.quickrent_management_be.mappers.TransportServiceMapper;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.repositories.TransportPackageRepository;
import com.bxt.quickrent_management_be.repositories.TransportServiceRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.impl.NotificationPushService;
import com.bxt.quickrent_management_be.services.impl.TransportPackageServiceImpl;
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
class TransportPackageServiceImplTest {

    @Mock private TransportPackageRepository transportPackageRepository;
    @Mock private TransportPackageMapper transportPackageMapper;
    @Mock private TransportServiceMapper transportServiceMapper;
    @Mock private UserRepository userRepository;
    @Mock private TransportServiceRepository transportServiceRepository;
    @Mock private RentalRequestRepository rentalRequestRepository;
    @Mock private NotificationPushService notificationPushService;

    @InjectMocks
    private TransportPackageServiceImpl packageService;

    private User driver;
    private User sender;
    private User receiver;
    private TransportService trip;
    private TransportPackageRequest request;

    @BeforeEach
    void setUp() {
        driver = new User();
        driver.setId(10L);

        sender = new User();
        sender.setId(20L);

        receiver = new User();
        receiver.setId(30L);

        trip = new TransportService();
        trip.setId(1L);
        trip.setDriver(driver);
        trip.setStatus(TransportStatus.PENDING);

        request = new TransportPackageRequest();
        request.setTransportServiceId(1L);
        request.setSenderId(20L);
        request.setReceiptId(30L);
    }

    @Test
    void requestDelivery_shouldAttachAllForeignKeysAndCreatedAt_whenTripPending() {
        TransportPackage mapped = new TransportPackage();
        TransportPackageResponse expected = new TransportPackageResponse();
        expected.setId(55L);

        when(transportServiceRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(userRepository.findById(20L)).thenReturn(Optional.of(sender));
        when(userRepository.findById(30L)).thenReturn(Optional.of(receiver));
        when(transportPackageMapper.toEntity(request)).thenReturn(mapped);
        when(transportPackageRepository.save(any(TransportPackage.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transportPackageMapper.toResponse(any(TransportPackage.class))).thenReturn(expected);

        TransportPackageResponse result = packageService.requestDelivery(request);

        ArgumentCaptor<TransportPackage> captor = ArgumentCaptor.forClass(TransportPackage.class);
        verify(transportPackageRepository).save(captor.capture());
        TransportPackage saved = captor.getValue();

        assertThat(result.getId()).isEqualTo(55L);
        assertThat(saved.getTransportService()).isSameAs(trip);
        assertThat(saved.getSender()).isSameAs(sender);
        assertThat(saved.getReceipt()).isSameAs(receiver);
        assertThat(saved.getRentalRequest()).isNull();
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void requestDelivery_shouldLinkRentalRequest_whenRentalRequestIdProvided() {
        RentalRequest rentalRequest = new RentalRequest();
        rentalRequest.setId(88L);
        request.setRentalRequestId(88L);

        TransportPackage mapped = new TransportPackage();
        TransportPackageResponse expected = new TransportPackageResponse();
        expected.setId(56L);
        expected.setRentalRequestId(88L);

        when(transportServiceRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(userRepository.findById(20L)).thenReturn(Optional.of(sender));
        when(userRepository.findById(30L)).thenReturn(Optional.of(receiver));
        when(rentalRequestRepository.findById(88L)).thenReturn(Optional.of(rentalRequest));
        when(transportPackageMapper.toEntity(request)).thenReturn(mapped);
        when(transportPackageRepository.save(any(TransportPackage.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transportPackageMapper.toResponse(any(TransportPackage.class))).thenReturn(expected);

        TransportPackageResponse result = packageService.requestDelivery(request);

        ArgumentCaptor<TransportPackage> captor = ArgumentCaptor.forClass(TransportPackage.class);
        verify(transportPackageRepository).save(captor.capture());

        assertThat(result.getRentalRequestId()).isEqualTo(88L);
        assertThat(captor.getValue().getRentalRequest()).isSameAs(rentalRequest);
    }

    @Test
    void requestDelivery_shouldThrowRentalRequestNotFound_whenRentalRequestIdMissing() {
        request.setRentalRequestId(999L);

        when(transportServiceRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(userRepository.findById(20L)).thenReturn(Optional.of(sender));
        when(userRepository.findById(30L)).thenReturn(Optional.of(receiver));
        when(rentalRequestRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> packageService.requestDelivery(request))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RENTAL_REQUEST_NOT_FOUND);
    }

    @Test
    void requestDelivery_shouldThrowInvalidRequest_whenTripNotPending() {
        trip.setStatus(TransportStatus.CONFIRMED);
        when(transportServiceRepository.findById(1L)).thenReturn(Optional.of(trip));

        assertThatThrownBy(() -> packageService.requestDelivery(request))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);
    }

    @Test
    void cancelDeliveryRequest_shouldThrowInvalidRequest_whenTripCompleted() {
        trip.setStatus(TransportStatus.COMPLETED);
        TransportPackage pkg = new TransportPackage();
        pkg.setId(7L);
        pkg.setSender(sender);
        pkg.setTransportService(trip);

        when(transportPackageRepository.findById(7L)).thenReturn(Optional.of(pkg));
        when(transportServiceRepository.findById(1L)).thenReturn(Optional.of(trip));

        assertThatThrownBy(() -> packageService.cancelDeliveryRequest(7L, 20L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);
    }

    @Test
    void cancelDeliveryRequest_shouldThrowInsufficientPermissions_whenNotSender() {
        TransportPackage pkg = new TransportPackage();
        pkg.setId(7L);
        pkg.setSender(sender);
        pkg.setTransportService(trip);

        when(transportPackageRepository.findById(7L)).thenReturn(Optional.of(pkg));

        assertThatThrownBy(() -> packageService.cancelDeliveryRequest(7L, 999L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);
    }
}
