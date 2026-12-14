package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.TransactionType;
import com.bxt.quickrent_management_be.dto.request.RatingRequest;
import com.bxt.quickrent_management_be.dto.response.RatingResponse;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.Rating;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.RatingMapper;
import com.bxt.quickrent_management_be.repositories.ItemRepository;
import com.bxt.quickrent_management_be.repositories.RatingRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.impl.NotificationPushService;
import com.bxt.quickrent_management_be.services.impl.RatingServiceImpl;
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
class RatingServiceImplTest {

    @Mock private RatingRepository ratingRepository;
    @Mock private RatingMapper ratingMapper;
    @Mock private UserRepository userRepository;
    @Mock private ItemRepository itemRepository;
    @Mock private NotificationPushService notificationPushService;

    @InjectMocks
    private RatingServiceImpl ratingService;

    @Test
    void createRating_shouldLinkItemAndSave_whenValidRequest() {
        User rater = new User();
        rater.setId(1L);
        rater.setFullName("Rater");

        User rated = new User();
        rated.setId(2L);

        Item item = new Item();
        item.setId(10L);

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
        when(userRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(rater));
        when(userRepository.findByIdAndDeletedAtIsNull(2L)).thenReturn(Optional.of(rated));
        when(itemRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(item));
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
    void createRating_shouldThrowConstraintViolation_whenDuplicateRating() {
        RatingRequest request = new RatingRequest();
        request.setTransactionType("RENTAL");
        request.setTransactionId(100L);
        request.setRaterId(1L);

        when(ratingRepository.existsByTransactionTypeAndTransactionIdAndRaterId(TransactionType.RENTAL, 100L, 1L))
                .thenReturn(true);

        assertThatThrownBy(() -> ratingService.createRating(request))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.CONSTRAINT_VIOLATION);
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
