package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.RentalStatus;
import com.bxt.quickrent_management_be.dto.enums.TransactionType;
import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.request.RatingRequest;
import com.bxt.quickrent_management_be.dto.response.ItemRatingsResponse;
import com.bxt.quickrent_management_be.dto.response.RatingResponse;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.Rating;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import com.bxt.quickrent_management_be.entities.TransportService;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.RatingMapper;
import com.bxt.quickrent_management_be.repositories.ItemRepository;
import com.bxt.quickrent_management_be.repositories.RatingRepository;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.repositories.RentalTransactionRepository;
import com.bxt.quickrent_management_be.repositories.TransportPackageRepository;
import com.bxt.quickrent_management_be.repositories.TransportPassengerRepository;
import com.bxt.quickrent_management_be.repositories.TransportServiceRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.impl.RatingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RatingServiceImplTest {

    @Mock private RatingRepository ratingRepository;
    @Mock private RatingMapper ratingMapper;
    @Mock private UserRepository userRepository;
    @Mock private ItemRepository itemRepository;
    @Mock private RentalRequestRepository rentalRequestRepository;
    @Mock private RentalTransactionRepository rentalTransactionRepository;
    @Mock private TransportServiceRepository transportServiceRepository;
    @Mock private TransportPackageRepository transportPackageRepository;
    @Mock private TransportPassengerRepository transportPassengerRepository;
    @Mock private NotificationPushService notificationPushService;

    @InjectMocks
    private RatingServiceImpl ratingService;

    @Test
    void createRating_shouldLinkItemAndSave_whenRentalCompletedAndParticipant() {
        User renter = new User();
        renter.setId(1L);
        renter.setFullName("Rater");

        User owner = new User();
        owner.setId(2L);

        Item item = new Item();
        item.setId(10L);
        item.setOwner(owner);

        RentalRequest rr = new RentalRequest();
        rr.setId(100L);
        rr.setItem(item);
        rr.setRenter(renter);
        rr.setStatus(RentalStatus.COMPLETED);

        RentalTransaction tx = new RentalTransaction();
        tx.setId(100L);
        tx.setRentalRequest(rr);

        RatingRequest request = new RatingRequest();
        request.setTransactionType("RENTAL");
        request.setTransactionId(100L);
        request.setRaterId(1L);
        request.setRatedUserId(2L);
        request.setItemId(10L);
        request.setRatingScore(5);

        Rating mapped = new Rating();
        mapped.setRatingScore(5);
        RatingResponse expected = new RatingResponse();
        expected.setId(77L);
        expected.setItemId(10L);

        when(ratingRepository.existsByTransactionTypeAndTransactionIdAndRaterId(TransactionType.RENTAL, 100L, 1L))
                .thenReturn(false);
        when(rentalTransactionRepository.findById(100L)).thenReturn(Optional.of(tx));
        when(userRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(renter));
        when(userRepository.findByIdAndDeletedAtIsNull(2L)).thenReturn(Optional.of(owner));
        when(ratingMapper.toEntity(request)).thenReturn(mapped);
        when(ratingRepository.save(any(Rating.class))).thenAnswer(inv -> inv.getArgument(0));
        when(ratingMapper.toResponse(any(Rating.class))).thenReturn(expected);

        RatingResponse response = ratingService.createRating(request);

        ArgumentCaptor<Rating> captor = ArgumentCaptor.forClass(Rating.class);
        verify(ratingRepository).save(captor.capture());

        assertThat(response.getItemId()).isEqualTo(10L);
        assertThat(captor.getValue().getItem()).isSameAs(item);
        assertThat(captor.getValue().getTransactionType()).isEqualTo(TransactionType.RENTAL);
    }

    @Test
    void createRating_shouldFail_whenRentalNotCompletedOrUserNotParticipant() {
        User renter = new User();
        renter.setId(1L);
        User owner = new User();
        owner.setId(2L);
        Item item = new Item();
        item.setId(10L);
        item.setOwner(owner);

        RentalRequest renting = new RentalRequest();
        renting.setId(101L);
        renting.setItem(item);
        renting.setRenter(renter);
        renting.setStatus(RentalStatus.RENTING);

        RatingRequest req = new RatingRequest();
        req.setTransactionType("RENTAL");
        req.setTransactionId(101L);
        req.setRaterId(1L);
        req.setRatedUserId(2L);
        req.setRatingScore(5);

        when(ratingRepository.existsByTransactionTypeAndTransactionIdAndRaterId(TransactionType.RENTAL, 101L, 1L))
                .thenReturn(false);
        when(rentalTransactionRepository.findById(101L)).thenReturn(Optional.empty());
        when(rentalRequestRepository.findById(101L)).thenReturn(Optional.of(renting));

        assertThatThrownBy(() -> ratingService.createRating(req))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);

        // Now mark COMPLETED, but test outsider (raterId = 99) -> 403
        renting.setStatus(RentalStatus.COMPLETED);
        req.setRaterId(99L);
        when(ratingRepository.existsByTransactionTypeAndTransactionIdAndRaterId(TransactionType.RENTAL, 101L, 99L))
                .thenReturn(false);

        assertThatThrownBy(() -> ratingService.createRating(req))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);
    }

    @Test
    void createRating_shouldFail_whenTransportNotCompleted() {
        TransportService trip = new TransportService();
        trip.setId(200L);
        trip.setStatus(TransportStatus.IN_PROGRESS);

        RatingRequest req = new RatingRequest();
        req.setTransactionType("TRANSPORT");
        req.setTransactionId(200L);
        req.setRaterId(1L);
        req.setRatedUserId(2L);
        req.setRatingScore(4);

        when(ratingRepository.existsByTransactionTypeAndTransactionIdAndRaterId(TransactionType.TRANSPORT, 200L, 1L))
                .thenReturn(false);
        when(transportServiceRepository.findById(200L)).thenReturn(Optional.of(trip));

        assertThatThrownBy(() -> ratingService.createRating(req))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);
    }

    @Test
    void createRating_shouldThrowConstraintViolation_whenDuplicateRating() {
        RatingRequest request = new RatingRequest();
        request.setTransactionType("RENTAL");
        request.setTransactionId(100L);
        request.setRaterId(1L);
        request.setRatedUserId(2L);

        when(ratingRepository.existsByTransactionTypeAndTransactionIdAndRaterId(TransactionType.RENTAL, 100L, 1L))
                .thenReturn(true);

        assertThatThrownBy(() -> ratingService.createRating(request))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.CONSTRAINT_VIOLATION);
    }

    @Test
    void getItemRatings_shouldReturnPaginatedListAndAverage() {
        Item item = new Item();
        item.setId(10L);
        Rating r = new Rating();
        r.setId(1L);
        RatingResponse dto = new RatingResponse();
        dto.setId(1L);
        dto.setRatingScore(5);

        when(itemRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(item));
        when(ratingRepository.findByItemId(eq(10L), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(r)));
        when(ratingMapper.toResponse(r)).thenReturn(dto);
        when(ratingRepository.calculateAverageScoreByItemId(10L)).thenReturn(4.8);

        ItemRatingsResponse resp = ratingService.getItemRatings(10L, 0, 10);

        assertThat(resp.itemId()).isEqualTo(10L);
        assertThat(resp.averageRating()).isEqualTo(4.8);
        assertThat(resp.totalRatings()).isEqualTo(1L);
        assertThat(resp.ratings().content()).hasSize(1);
    }

    @Test
    void calculateAverageRatingByItemId_shouldReturnAverageFromRepository() {
        Item item = new Item();
        item.setId(10L);

        when(itemRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(item));
        when(ratingRepository.calculateAverageScoreByItemId(10L)).thenReturn(4.5);

        double avg = ratingService.calculateAverageRatingByItemId(10L);

        assertThat(avg).isEqualTo(4.5);
    }

    @Test
    void calculateAverageRatingByItemId_shouldThrowItemNotFound_whenItemMissing() {
        when(itemRepository.findByIdAndDeletedAtIsNull(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ratingService.calculateAverageRatingByItemId(99L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ITEM_NOT_FOUND);
    }
}
