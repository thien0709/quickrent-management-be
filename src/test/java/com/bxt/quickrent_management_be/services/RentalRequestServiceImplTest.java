package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.DepositStatus;
import com.bxt.quickrent_management_be.dto.enums.ItemAvailability;
import com.bxt.quickrent_management_be.dto.enums.PaymentMethod;
import com.bxt.quickrent_management_be.dto.enums.PaymentStatus;
import com.bxt.quickrent_management_be.dto.enums.RentalStatus;
import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;
import com.bxt.quickrent_management_be.dto.response.RentalRequestResponse;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.RentalRequestMapper;
import com.bxt.quickrent_management_be.repositories.ItemRepository;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.repositories.RentalTransactionRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.impl.NotificationPushService;
import com.bxt.quickrent_management_be.services.impl.RentalRequestServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RentalRequestServiceImplTest {

    @Mock private RentalRequestRepository rentalRequestRepository;
    @Mock private UserRepository userRepository;
    @Mock private ItemRepository itemRepository;
    @Mock private RentalRequestMapper rentalRequestMapper;
    @Mock private RentalTransactionService rentalTransactionService;
    @Mock private RentalTransactionRepository rentalTransactionRepository;
    @Mock private NotificationPushService notificationPushService;

    @InjectMocks
    private RentalRequestServiceImpl rentalRequestService;

    private User owner;
    private User renter;
    private Item item;
    private Instant futureStart;
    private Instant futureEnd;

    @BeforeEach
    void setUp() {
        owner = new User();
        owner.setId(10L);
        owner.setUsername("owner");
        owner.setIsActive(true);

        renter = new User();
        renter.setId(20L);
        renter.setUsername("renter");
        renter.setIsActive(true);

        item = new Item();
        item.setId(100L);
        item.setOwner(owner);
        item.setRentalPricePerHour(new BigDecimal("50000.00"));
        item.setDepositAmount(new BigDecimal("200000.00"));
        item.setIsActive(true);
        item.setAvailabilityStatus(ItemAvailability.AVAILABLE);

        futureStart = Instant.now().plus(2, ChronoUnit.HOURS);
        futureEnd = futureStart.plus(150, ChronoUnit.MINUTES); // 2h 30m -> ceil = 3 hours
    }

    @Test
    void createRentalRequest_shouldIgnoreSpoofedTotalPriceAndComputeOnServer() {
        RentalRequestRequest dto = new RentalRequestRequest();
        dto.setItemId(100L);
        dto.setRentalStartTime(futureStart);
        dto.setRentalEndTime(futureEnd);
        dto.setTotalPrice(new BigDecimal("0.01")); // tampered by client
        dto.setPaymentMethod("CASH");

        RentalRequest mapped = new RentalRequest();
        mapped.setRentalStartTime(futureStart);
        mapped.setRentalEndTime(futureEnd);

        when(itemRepository.findByIdAndDeletedAtIsNull(100L)).thenReturn(Optional.of(item));
        when(userRepository.findByIdAndDeletedAtIsNull(20L)).thenReturn(Optional.of(renter));
        when(rentalRequestRepository.existsOverlappingRequest(eq(100L), isNull(), anyCollection(), eq(futureStart), eq(futureEnd)))
                .thenReturn(false);
        when(rentalRequestMapper.toEntity(dto)).thenReturn(mapped);
        when(rentalRequestRepository.save(any(RentalRequest.class))).thenAnswer(inv -> {
            RentalRequest r = inv.getArgument(0);
            r.setId(500L);
            return r;
        });
        when(rentalRequestMapper.toResponse(any(RentalRequest.class))).thenAnswer(inv -> {
            RentalRequest r = inv.getArgument(0);
            RentalRequestResponse resp = new RentalRequestResponse();
            resp.setId(r.getId());
            resp.setTotalPrice(r.getTotalPrice());
            resp.setStatus(r.getStatus().name());
            return resp;
        });

        RentalRequestResponse response = rentalRequestService.createRentalRequest(dto, 20L);

        ArgumentCaptor<RentalRequest> captor = ArgumentCaptor.forClass(RentalRequest.class);
        verify(rentalRequestRepository).save(captor.capture());
        assertThat(captor.getValue().getTotalPrice()).isEqualByComparingTo("150000.00");
        assertThat(captor.getValue().getStatus()).isEqualTo(RentalStatus.PENDING);
        assertThat(response.getTotalPrice()).isEqualByComparingTo("150000.00");
    }

    @Test
    void createRentalRequest_shouldThrowConstraintViolation_whenTimeSlotOverlaps() {
        RentalRequestRequest dto = new RentalRequestRequest();
        dto.setItemId(100L);
        dto.setRentalStartTime(futureStart);
        dto.setRentalEndTime(futureEnd);
        dto.setPaymentMethod("CASH");

        when(itemRepository.findByIdAndDeletedAtIsNull(100L)).thenReturn(Optional.of(item));
        when(userRepository.findByIdAndDeletedAtIsNull(20L)).thenReturn(Optional.of(renter));
        when(rentalRequestRepository.existsOverlappingRequest(eq(100L), isNull(), anyCollection(), eq(futureStart), eq(futureEnd)))
                .thenReturn(true);

        assertThatThrownBy(() -> rentalRequestService.createRentalRequest(dto, 20L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.CONSTRAINT_VIOLATION);

        verify(rentalRequestRepository, never()).save(any());
    }

    @Test
    void createRentalRequest_shouldThrowItemNotFound_whenItemSoftDeleted() {
        RentalRequestRequest dto = new RentalRequestRequest();
        dto.setItemId(100L);
        dto.setRentalStartTime(futureStart);
        dto.setRentalEndTime(futureEnd);
        dto.setPaymentMethod("CASH");

        when(itemRepository.findByIdAndDeletedAtIsNull(100L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalRequestService.createRentalRequest(dto, 20L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ITEM_NOT_FOUND);
    }

    @Test
    void createRentalRequest_shouldRejectInactiveItemAndInvalidTimeRanges() {
        item.setIsActive(false);
        RentalRequestRequest dto = new RentalRequestRequest();
        dto.setItemId(100L);
        dto.setRentalStartTime(futureStart);
        dto.setRentalEndTime(futureEnd);
        dto.setPaymentMethod("CASH");

        when(itemRepository.findByIdAndDeletedAtIsNull(100L)).thenReturn(Optional.of(item));

        assertThatThrownBy(() -> rentalRequestService.createRentalRequest(dto, 20L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);

        // End time before start time
        RentalRequestRequest reversed = new RentalRequestRequest();
        reversed.setItemId(100L);
        reversed.setRentalStartTime(futureEnd);
        reversed.setRentalEndTime(futureStart);

        assertThatThrownBy(() -> rentalRequestService.createRentalRequest(reversed, 20L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);

        // Past start time
        RentalRequestRequest past = new RentalRequestRequest();
        past.setItemId(100L);
        past.setRentalStartTime(Instant.now().minus(1, ChronoUnit.HOURS));
        past.setRentalEndTime(Instant.now().plus(2, ChronoUnit.HOURS));

        assertThatThrownBy(() -> rentalRequestService.createRentalRequest(past, 20L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);
    }

    @Test
    void confirmRentalRequest_shouldUsePessimisticLockKeepItemAvailableAndCreateTransaction() {
        RentalRequest req = buildRequest(1L, RentalStatus.PENDING);
        RentalRequest conflicting = buildRequest(2L, RentalStatus.PENDING);

        when(rentalRequestRepository.findById(1L)).thenReturn(Optional.of(req));
        when(itemRepository.findByIdAndDeletedAtIsNullForUpdate(100L)).thenReturn(Optional.of(item));
        when(rentalRequestRepository.existsOverlappingRequest(eq(100L), eq(1L), anyCollection(), eq(futureStart), eq(futureEnd)))
                .thenReturn(false);
        when(rentalTransactionRepository.findByRentalRequest(req)).thenReturn(Optional.empty());
        when(rentalTransactionService.generateTransactionCode()).thenReturn("TX-12345678");
        when(rentalRequestRepository.findConflictingRequests(100L, 1L, futureStart, futureEnd))
                .thenReturn(List.of(conflicting));
        when(rentalRequestRepository.save(any(RentalRequest.class))).thenAnswer(inv -> inv.getArgument(0));
        when(rentalRequestMapper.toResponse(any(RentalRequest.class))).thenReturn(new RentalRequestResponse());

        rentalRequestService.confirmRentalRequest(1L, new JwtPrincipal(10L, "owner", "USER"));

        verify(itemRepository).findByIdAndDeletedAtIsNullForUpdate(100L);
        assertThat(item.getAvailabilityStatus()).isEqualTo(ItemAvailability.AVAILABLE);
        assertThat(req.getStatus()).isEqualTo(RentalStatus.CONFIRMED);
        assertThat(conflicting.getStatus()).isEqualTo(RentalStatus.REJECTED);

        ArgumentCaptor<RentalTransaction> txCaptor = ArgumentCaptor.forClass(RentalTransaction.class);
        verify(rentalTransactionRepository).save(txCaptor.capture());
        assertThat(txCaptor.getValue().getAmount()).isEqualByComparingTo("150000.00");
        assertThat(txCaptor.getValue().getDepositStatus()).isEqualTo(DepositStatus.HELD);
    }

    @Test
    void confirmRentalRequest_shouldFailOnConcurrentOverlapUnderLock() {
        RentalRequest req = buildRequest(1L, RentalStatus.PENDING);

        when(rentalRequestRepository.findById(1L)).thenReturn(Optional.of(req));
        when(itemRepository.findByIdAndDeletedAtIsNullForUpdate(100L)).thenReturn(Optional.of(item));
        when(rentalRequestRepository.existsOverlappingRequest(eq(100L), eq(1L), anyCollection(), eq(futureStart), eq(futureEnd)))
                .thenReturn(true);

        assertThatThrownBy(() -> rentalRequestService.confirmRentalRequest(1L, new JwtPrincipal(10L, "owner", "USER")))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.CONSTRAINT_VIOLATION);

        verify(rentalTransactionRepository, never()).save(any());
    }

    @Test
    void getAndUpdateRentalRequest_shouldEnforceAntiIdorAndBlockStatusTampering() {
        RentalRequest req = buildRequest(1L, RentalStatus.PENDING);
        when(rentalRequestRepository.findById(1L)).thenReturn(Optional.of(req));

        JwtPrincipal outsider = new JwtPrincipal(99L, "hacker", "USER");
        JwtPrincipal renterPrincipal = new JwtPrincipal(20L, "renter", "USER");
        JwtPrincipal adminPrincipal = new JwtPrincipal(1L, "admin", "ADMIN");

        assertThatThrownBy(() -> rentalRequestService.getRentalRequestById(1L, outsider))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);

        when(rentalRequestMapper.toResponse(req)).thenReturn(new RentalRequestResponse());
        assertThat(rentalRequestService.getRentalRequestById(1L, adminPrincipal)).isNotNull();

        RentalRequestRequest statusTamper = new RentalRequestRequest();
        statusTamper.setStatus("COMPLETED");

        assertThatThrownBy(() -> rentalRequestService.updateRentalRequest(1L, statusTamper, renterPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);

        assertThatThrownBy(() -> rentalRequestService.updateRentalRequest(1L, new RentalRequestRequest(), outsider))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);
    }

    @Test
    void cancelRentalRequest_shouldSyncTransactionPaymentAndDepositOnConfirmedCancel() {
        RentalRequest req = buildRequest(1L, RentalStatus.CONFIRMED);
        RentalTransaction tx = new RentalTransaction();
        tx.setId(77L);
        tx.setRentalRequest(req);
        tx.setPaymentStatus(PaymentStatus.PAID);
        tx.setDepositStatus(DepositStatus.HELD);

        when(rentalRequestRepository.findById(1L)).thenReturn(Optional.of(req));
        when(rentalTransactionRepository.findByRentalRequest(req)).thenReturn(Optional.of(tx));
        when(rentalRequestRepository.save(any(RentalRequest.class))).thenAnswer(inv -> inv.getArgument(0));
        when(rentalRequestMapper.toResponse(any(RentalRequest.class))).thenReturn(new RentalRequestResponse());

        rentalRequestService.cancelRentalRequest(1L, new JwtPrincipal(20L, "renter", "USER"));

        assertThat(req.getStatus()).isEqualTo(RentalStatus.CANCELLED);
        assertThat(tx.getPaymentStatus()).isEqualTo(PaymentStatus.REFUNDED);
        assertThat(tx.getDepositStatus()).isEqualTo(DepositStatus.REFUNDED);
        verify(rentalTransactionRepository).save(tx);
    }

    @Test
    void completeRentalRequest_shouldRequirePaidTransaction() {
        RentalRequest req = buildRequest(1L, RentalStatus.RETURNED);
        RentalTransaction unpaidTx = new RentalTransaction();
        unpaidTx.setPaymentStatus(PaymentStatus.PENDING);

        when(rentalRequestRepository.findById(1L)).thenReturn(Optional.of(req));
        when(rentalTransactionRepository.findByRentalRequest(req)).thenReturn(Optional.of(unpaidTx));

        assertThatThrownBy(() -> rentalRequestService.completeRentalRequest(1L, new JwtPrincipal(10L, "owner", "USER")))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);

        unpaidTx.setPaymentStatus(PaymentStatus.PAID);
        when(rentalRequestRepository.save(any(RentalRequest.class))).thenAnswer(inv -> inv.getArgument(0));
        when(rentalRequestMapper.toResponse(any(RentalRequest.class))).thenReturn(new RentalRequestResponse());

        rentalRequestService.completeRentalRequest(1L, new JwtPrincipal(10L, "owner", "USER"));
        assertThat(req.getStatus()).isEqualTo(RentalStatus.COMPLETED);
    }

    private RentalRequest buildRequest(Long id, RentalStatus status) {
        RentalRequest req = new RentalRequest();
        req.setId(id);
        req.setItem(item);
        req.setRenter(renter);
        req.setRentalStartTime(futureStart);
        req.setRentalEndTime(futureEnd);
        req.setTotalPrice(new BigDecimal("150000.00"));
        req.setPaymentMethod(PaymentMethod.CASH);
        req.setStatus(status);
        return req;
    }
}
