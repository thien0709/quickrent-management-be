package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.RentalStatus;
import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.request.RatingRequest;
import com.bxt.quickrent_management_be.dto.request.TransactionImageRequest;
import com.bxt.quickrent_management_be.dto.request.TransportPackageRequest;
import com.bxt.quickrent_management_be.dto.request.TransportPassengerRequest;
import com.bxt.quickrent_management_be.dto.request.TransportServiceRequest;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.ItemImage;
import com.bxt.quickrent_management_be.entities.Notification;
import com.bxt.quickrent_management_be.entities.Rating;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import com.bxt.quickrent_management_be.entities.TransportPackage;
import com.bxt.quickrent_management_be.entities.TransportPassenger;
import com.bxt.quickrent_management_be.entities.TransportService;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.NotificationMapper;
import com.bxt.quickrent_management_be.mappers.RatingMapper;
import com.bxt.quickrent_management_be.mappers.TransactionImageMapper;
import com.bxt.quickrent_management_be.mappers.TransportPackageMapper;
import com.bxt.quickrent_management_be.mappers.TransportPassengerMapper;
import com.bxt.quickrent_management_be.mappers.TransportServiceMapper;
import com.bxt.quickrent_management_be.repositories.ItemImageRepository;
import com.bxt.quickrent_management_be.repositories.ItemRepository;
import com.bxt.quickrent_management_be.repositories.NotificationRepository;
import com.bxt.quickrent_management_be.repositories.RatingRepository;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.repositories.RentalTransactionRepository;
import com.bxt.quickrent_management_be.repositories.TransactionImageRepository;
import com.bxt.quickrent_management_be.repositories.TransportPackageRepository;
import com.bxt.quickrent_management_be.repositories.TransportPassengerRepository;
import com.bxt.quickrent_management_be.repositories.TransportServiceRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.impl.ItemImageServiceImpl;
import com.bxt.quickrent_management_be.services.NotificationPushService;
import com.bxt.quickrent_management_be.services.impl.NotificationServiceImpl;
import com.bxt.quickrent_management_be.services.impl.RatingServiceImpl;
import com.bxt.quickrent_management_be.services.impl.TransactionImageServiceImpl;
import com.bxt.quickrent_management_be.services.impl.TransportPackageServiceImpl;
import com.bxt.quickrent_management_be.services.impl.TransportPassengerServiceImpl;
import com.bxt.quickrent_management_be.services.impl.TransportServiceServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SecurityAndAntiIdorServicesTest {

    @Mock private ItemImageRepository itemImageRepository;
    @Mock private CloudinaryService cloudinaryService;
    @Mock private NotificationMapper notificationMapper;
    @Mock private NotificationRepository notificationRepository;
    @Mock private UserRepository userRepository;
    @Mock private RatingRepository ratingRepository;
    @Mock private RatingMapper ratingMapper;
    @Mock private ItemRepository itemRepository;
    @Mock private NotificationPushService notificationPushService;
    @Mock private TransactionImageRepository transactionImageRepository;
    @Mock private RentalTransactionRepository rentalTransactionRepository;
    @Mock private TransactionImageMapper transactionImageMapper;
    @Mock private RentalRequestRepository rentalRequestRepository;
    @Mock private TransportServiceRepository transportServiceRepository;
    @Mock private TransportServiceMapper transportServiceMapper;
    @Mock private TransportPassengerRepository transportPassengerRepository;
    @Mock private TransportPackageRepository transportPackageRepository;
    @Mock private TransportPackageMapper transportPackageMapper;
    @Mock private TransportPassengerMapper transportPassengerMapper;

    private final JwtPrincipal ownerPrincipal = new JwtPrincipal(10L, "owner", "USER");
    private final JwtPrincipal otherUserPrincipal = new JwtPrincipal(20L, "other", "USER");
    private final JwtPrincipal adminPrincipal = new JwtPrincipal(1L, "admin", "ADMIN");

    @Test
    void itemImageDelete_shouldDenyNonOwnerAndAllowOwnerOrAdmin() {
        ItemImageServiceImpl service = new ItemImageServiceImpl(itemImageRepository, cloudinaryService);
        User owner = new User();
        owner.setId(10L);
        Item item = new Item();
        item.setId(5L);
        item.setOwner(owner);
        ItemImage img = new ItemImage();
        img.setId(7L);
        img.setItem(item);

        when(itemImageRepository.findById(7L)).thenReturn(Optional.of(img));

        assertThatThrownBy(() -> service.deleteImage(5L, 7L, otherUserPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);

        service.deleteImage(5L, 7L, ownerPrincipal);
        verify(itemImageRepository).delete(img);
    }

    @Test
    void notificationAccess_shouldDenyNonOwnerForReadAndUpdate() {
        NotificationServiceImpl service = new NotificationServiceImpl(notificationMapper, notificationRepository, userRepository);
        User owner = new User();
        owner.setId(10L);
        Notification notification = new Notification();
        notification.setId(3L);
        notification.setUser(owner);

        when(notificationRepository.findById(3L)).thenReturn(Optional.of(notification));

        assertThatThrownBy(() -> service.getNotificationById(3L, otherUserPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);

        assertThatThrownBy(() -> service.updateNotificationStatus(3L, true, otherUserPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);

        assertThatThrownBy(() -> service.getNotificationsByUserId(10L, otherUserPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);

        assertThat(service.getNotificationById(3L, ownerPrincipal)).isSameAs(notification);
        assertThat(service.getNotificationById(3L, adminPrincipal)).isSameAs(notification);
    }

    @Test
    void ratingService_shouldOverrideSpoofedRaterIdAndDenyNonRaterEditDelete() {
        RatingServiceImpl service = new RatingServiceImpl(
                ratingRepository, ratingMapper, userRepository, itemRepository,
                rentalRequestRepository, rentalTransactionRepository,
                transportServiceRepository, transportPackageRepository, transportPassengerRepository,
                notificationPushService);

        RatingRequest spoofedSelf = new RatingRequest();
        spoofedSelf.setTransactionType("RENTAL");
        spoofedSelf.setTransactionId(1L);
        spoofedSelf.setRaterId(999L); // spoofed
        spoofedSelf.setRatedUserId(10L); // same as principal 10L

        assertThatThrownBy(() -> service.createRating(spoofedSelf, ownerPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);
        assertThat(spoofedSelf.getRaterId()).isEqualTo(10L);

        User rater = new User();
        rater.setId(10L);
        User rated = new User();
        rated.setId(20L);
        Rating existing = new Rating();
        existing.setId(8L);
        existing.setRater(rater);
        existing.setRatedUser(rated);

        when(ratingRepository.findById(8L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.updateRating(8L, new RatingRequest(), otherUserPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);

        assertThatThrownBy(() -> service.deleteRating(8L, otherUserPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);
    }

    @Test
    void transactionImageUpload_shouldBlockUnauthorizedUserBeforeCloudinaryUpload() {
        TransactionImageServiceImpl service = new TransactionImageServiceImpl(
                transactionImageRepository, rentalTransactionRepository, cloudinaryService,
                transactionImageMapper, rentalRequestRepository, notificationPushService);

        User owner = new User();
        owner.setId(10L);
        User renter = new User();
        renter.setId(20L);
        Item item = new Item();
        item.setOwner(owner);
        RentalRequest rr = new RentalRequest();
        rr.setItem(item);
        rr.setRenter(renter);
        rr.setStatus(RentalStatus.CONFIRMED);
        RentalTransaction tx = new RentalTransaction();
        tx.setId(50L);
        tx.setRentalRequest(rr);

        when(rentalTransactionRepository.findById(50L)).thenReturn(Optional.of(tx));

        TransactionImageRequest req = new TransactionImageRequest();
        req.setImageType("PICKUP");
        req.setImages(List.of(new MockMultipartFile("images", "a.jpg", "image/jpeg", new byte[]{1, 2})));

        // Renter cannot upload PICKUP photos
        assertThatThrownBy(() -> service.uploadImage(req, 50L, otherUserPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);

        verify(cloudinaryService, never()).uploadFile(any());
    }

    @Test
    void transportServicesAndBookings_shouldEnforceOwnershipAndStateLock() {
        TransportServiceServiceImpl tsService = new TransportServiceServiceImpl(
                transportServiceRepository, transportServiceMapper, userRepository, notificationPushService,
                transportPassengerRepository, transportPackageRepository, transportPackageMapper, transportPassengerMapper);
        TransportPackageServiceImpl pkgService = new TransportPackageServiceImpl(
                transportPackageRepository, transportPackageMapper, transportServiceMapper, userRepository,
                transportServiceRepository, rentalRequestRepository, notificationPushService);
        TransportPassengerServiceImpl paxService = new TransportPassengerServiceImpl(
                transportPassengerRepository, transportServiceRepository, userRepository,
                transportPassengerMapper, transportServiceMapper, notificationPushService);

        User driver = new User();
        driver.setId(10L);
        User sender = new User();
        sender.setId(20L);
        User receiver = new User();
        receiver.setId(30L);

        TransportService trip = new TransportService();
        trip.setId(1L);
        trip.setDriver(driver);
        trip.setStatus(TransportStatus.PENDING);

        when(transportServiceRepository.findById(1L)).thenReturn(Optional.of(trip));

        assertThatThrownBy(() -> tsService.updateTransportService(1L, new TransportServiceRequest(), otherUserPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);

        trip.setStatus(TransportStatus.COMPLETED);
        assertThatThrownBy(() -> tsService.updateTransportService(1L, new TransportServiceRequest(), ownerPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);
        trip.setStatus(TransportStatus.PENDING);

        assertThatThrownBy(() -> tsService.getPassengersByServiceId(1L, otherUserPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);

        TransportPackage pkg = new TransportPackage();
        pkg.setId(2L);
        pkg.setSender(sender);
        pkg.setReceipt(receiver);
        pkg.setTransportService(trip);
        when(transportPackageRepository.findById(2L)).thenReturn(Optional.of(pkg));

        assertThatThrownBy(() -> pkgService.updateTransportPackage(2L, new TransportPackageRequest(), ownerPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);

        TransportPassenger pax = new TransportPassenger();
        pax.setId(3L);
        pax.setUser(sender);
        pax.setTransportService(trip);
        when(transportPassengerRepository.findById(3L)).thenReturn(Optional.of(pax));

        assertThatThrownBy(() -> paxService.deleteTransportPassenger(3L, ownerPrincipal))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_PERMISSIONS);
    }
}
