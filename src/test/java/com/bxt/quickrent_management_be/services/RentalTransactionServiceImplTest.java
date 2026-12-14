package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.DepositStatus;
import com.bxt.quickrent_management_be.dto.enums.PaymentStatus;
import com.bxt.quickrent_management_be.dto.enums.RentalStatus;
import com.bxt.quickrent_management_be.dto.request.SettleDepositRequest;
import com.bxt.quickrent_management_be.dto.response.RentalTransactionResponse;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.RentalTransactionMapper;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.repositories.RentalTransactionRepository;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.impl.NotificationPushService;
import com.bxt.quickrent_management_be.services.impl.RentalTransactionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RentalTransactionServiceImplTest {

    @Mock private RentalTransactionRepository rentalTransactionRepository;
    @Mock private RentalTransactionMapper rentalTransactionMapper;
    @Mock private RentalRequestRepository rentalRequestRepository;
    @Mock private NotificationPushService notificationPushService;

    @InjectMocks
    private RentalTransactionServiceImpl rentalTransactionService;

    private RentalRequest request;
    private RentalTransaction transaction;
    private final JwtPrincipal ownerPrincipal = new JwtPrincipal(10L, "owner", "USER");
    private final JwtPrincipal renterPrincipal = new JwtPrincipal(20L, "renter", "USER");
    private final JwtPrincipal outsiderPrincipal = new JwtPrincipal(99L, "outsider", "USER");
    private final JwtPrincipal adminPrincipal = new JwtPrincipal(1L, "admin", "ADMIN");

    @BeforeEach
    void setUp() {
        User owner = new User();
        owner.setId(10L);
        User renter = new User();
        renter.setId(20L);
        Item item = new Item();
        item.setId(100L);
        item.setOwner(owner);

        request = new RentalRequest();
        request.setId(1L);
        request.setItem(item);
        request.setRenter(renter);
        request.setStatus(RentalStatus.CONFIRMED);

        transaction = new RentalTransaction();
        transaction.setId(50L);
        transaction.setTransactionCode("TX-ABCD1234");
        transaction.setRentalRequest(request);
        transaction.setAmount(new BigDecimal("150000.00"));
        transaction.setDepositAmount(new BigDecimal("200000.00"));
        transaction.setDepositStatus(DepositStatus.HELD);
        transaction.setPaymentStatus(PaymentStatus.PENDING);
        transaction.setPenaltyAmount(BigDecimal.ZERO);
    }

    @Test
    void getRentalTransactionById_shouldDenyOutsiderAndAllowParticipantsOrAdmin() {
        when(rentalTransactionRepository.findById(50L)).thenReturn(Optional.of(transaction));
        when(rentalTransactionMapper.toResponse(transaction)).thenReturn(new RentalTransactionResponse());

        assertThatThrownBy(() -> rentalTransactionService.getRentalTransactionById(50L, outsiderPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);

        assertThat(rentalTransactionService.getRentalTransactionById(50L, ownerPrincipal)).isNotNull();
        assertThat(rentalTransactionService.getRentalTransactionById(50L, renterPrincipal)).isNotNull();
        assertThat(rentalTransactionService.getRentalTransactionById(50L, adminPrincipal)).isNotNull();
    }

    @Test
    void confirmPayment_shouldAllowOwnerToSetPaidAndDenyRenterOrInvalidTransitions() {
        when(rentalTransactionRepository.findById(50L)).thenReturn(Optional.of(transaction));
        when(rentalTransactionRepository.save(any(RentalTransaction.class))).thenAnswer(inv -> inv.getArgument(0));
        when(rentalTransactionMapper.toResponse(any(RentalTransaction.class))).thenReturn(new RentalTransactionResponse());

        assertThatThrownBy(() -> rentalTransactionService.confirmPickupAndUpdateStatus(50L, "PAID", renterPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);

        assertThatThrownBy(() -> rentalTransactionService.confirmPickupAndUpdateStatus(50L, "PAID", outsiderPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);

        rentalTransactionService.confirmPickupAndUpdateStatus(50L, "PAID", ownerPrincipal);
        assertThat(transaction.getPaymentStatus()).isEqualTo(PaymentStatus.PAID);

        // Cannot revert PAID back to PENDING
        assertThatThrownBy(() -> rentalTransactionService.confirmPickupAndUpdateStatus(50L, "PENDING", adminPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);
    }

    @Test
    void settleDeposit_shouldValidateRoleStateAndPenaltyAmounts() {
        request.setStatus(RentalStatus.RETURNED);
        when(rentalTransactionRepository.findById(50L)).thenReturn(Optional.of(transaction));
        when(rentalTransactionRepository.save(any(RentalTransaction.class))).thenAnswer(inv -> inv.getArgument(0));
        when(rentalTransactionMapper.toResponse(any(RentalTransaction.class))).thenReturn(new RentalTransactionResponse());

        SettleDepositRequest partialReq = new SettleDepositRequest();
        partialReq.setDepositStatus("PARTIALLY_REFUNDED");
        partialReq.setPenaltyAmount(new BigDecimal("50000.00"));

        // Renter cannot settle deposit
        assertThatThrownBy(() -> rentalTransactionService.settleDeposit(50L, partialReq, renterPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);

        // Penalty >= deposit invalid for PARTIALLY_REFUNDED
        SettleDepositRequest invalidPartial = new SettleDepositRequest();
        invalidPartial.setDepositStatus("PARTIALLY_REFUNDED");
        invalidPartial.setPenaltyAmount(new BigDecimal("200000.00"));
        assertThatThrownBy(() -> rentalTransactionService.settleDeposit(50L, invalidPartial, ownerPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);

        // Valid partial settlement by owner
        rentalTransactionService.settleDeposit(50L, partialReq, ownerPrincipal);
        assertThat(transaction.getDepositStatus()).isEqualTo(DepositStatus.PARTIALLY_REFUNDED);
        assertThat(transaction.getPenaltyAmount()).isEqualByComparingTo("50000.00");

        // Cannot settle twice once no longer HELD
        assertThatThrownBy(() -> rentalTransactionService.settleDeposit(50L, partialReq, ownerPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);
    }
}
