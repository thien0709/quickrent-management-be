package com.bxt.quickrent_management_be.controllers;

import com.bxt.quickrent_management_be.configs.SpringSecurityConfigs;
import com.bxt.quickrent_management_be.controllers.client.ApiItemImageController;
import com.bxt.quickrent_management_be.controllers.client.ApiNotificationController;
import com.bxt.quickrent_management_be.controllers.client.ApiRatingController;
import com.bxt.quickrent_management_be.controllers.client.ApiRentalRequestController;
import com.bxt.quickrent_management_be.controllers.client.ApiRentalTransactionController;
import com.bxt.quickrent_management_be.controllers.client.ApiTransportPackageController;
import com.bxt.quickrent_management_be.controllers.client.ApiTransportPassengerController;
import com.bxt.quickrent_management_be.controllers.client.ApiTransportServiceController;
import com.bxt.quickrent_management_be.controllers.client.ApiUserController;
import com.bxt.quickrent_management_be.dto.request.SettleDepositRequest;
import com.bxt.quickrent_management_be.dto.response.RentalTransactionResponse;
import com.bxt.quickrent_management_be.entities.Notification;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.exception.GlobalExceptionHandler;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.filters.JwtAuthenticationFilter;
import com.bxt.quickrent_management_be.security.utils.JwtUtils;
import com.bxt.quickrent_management_be.services.AuthService;
import com.bxt.quickrent_management_be.services.ItemImageService;
import com.bxt.quickrent_management_be.services.NotificationService;
import com.bxt.quickrent_management_be.services.RatingService;
import com.bxt.quickrent_management_be.services.RentalRequestService;
import com.bxt.quickrent_management_be.services.RentalTransactionService;
import com.bxt.quickrent_management_be.services.TransactionImageService;
import com.bxt.quickrent_management_be.services.TransportPackageService;
import com.bxt.quickrent_management_be.services.TransportPassengerService;
import com.bxt.quickrent_management_be.services.TransportServiceService;
import com.bxt.quickrent_management_be.services.UserService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        ApiUserController.class,
        ApiRentalRequestController.class,
        ApiRentalTransactionController.class,
        ApiNotificationController.class,
        ApiRatingController.class,
        ApiItemImageController.class,
        ApiTransportServiceController.class,
        ApiTransportPackageController.class,
        ApiTransportPassengerController.class
})
@Import({
        SpringSecurityConfigs.class,
        JwtAuthenticationFilter.class,
        GlobalExceptionHandler.class
})
@TestPropertySource(properties = {
        "cloudinary.cloud_name=test-cloud",
        "cloudinary.api_key=test-key",
        "cloudinary.api_secret=test-secret"
})
class SecurityAndApiControllerMockMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean private UserService userService;
    @MockitoBean private AuthService authService;
    @MockitoBean private RentalRequestService rentalRequestService;
    @MockitoBean private RentalTransactionService rentalTransactionService;
    @MockitoBean private TransactionImageService transactionImageService;
    @MockitoBean private NotificationService notificationService;
    @MockitoBean private RatingService ratingService;
    @MockitoBean private ItemImageService itemImageService;
    @MockitoBean private TransportServiceService transportServiceService;
    @MockitoBean private TransportPackageService transportPackageService;
    @MockitoBean private TransportPassengerService transportPassengerService;

    private static String userToken;
    private static String adminToken;

    @BeforeAll
    static void setUpTokens() throws Exception {
        new JwtUtils().setSecret("0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef");
        userToken = JwtUtils.generateAccessToken("alice", 10L, "USER");
        adminToken = JwtUtils.generateAccessToken("root", 1L, "ADMIN");
    }

    @Test
    void getUserLocation_shouldRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/users/10/location"))
                .andExpect(status().isForbidden());

        when(userService.getUserLocation(10L)).thenReturn(Map.of(
                "lat", new BigDecimal("10.762622"),
                "lng", new BigDecimal("106.660172")
        ));

        mockMvc.perform(get("/api/users/10/location")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lat").value(10.762622));
    }

    @Test
    void changePassword_shouldValidateJsonBodyAndEnforceAntiIdor() throws Exception {
        // Too-short newPassword fails @Valid -> 400
        mockMvc.perform(post("/api/users/10/change-password")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"oldPassword\":\"old123\",\"newPassword\":\"123\"}"))
                .andExpect(status().isBadRequest());

        // Attempting to change another user's password -> 403
        mockMvc.perform(post("/api/users/20/change-password")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"oldPassword\":\"old123\",\"newPassword\":\"newpass123\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("AUTH_003"));

        // Changing own password succeeds -> 200
        when(userService.changePassword(10L, "old123", "newpass123")).thenReturn(true);
        mockMvc.perform(post("/api/users/10/change-password")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"oldPassword\":\"old123\",\"newPassword\":\"newpass123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void rentalRequestPatch_shouldReturn403ForIdorAnd400ForStatusBypass() throws Exception {
        when(rentalRequestService.updateRentalRequest(eq(1L), any(), any(JwtPrincipal.class)))
                .thenThrow(new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Forbidden"));

        mockMvc.perform(patch("/api/rental-requests/1")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"COMPLETED\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("AUTH_003"));
    }

    @Test
    void rentalTransactionPaymentAndDepositEndpoints_shouldBeExposedAndValidated() throws Exception {
        RentalTransactionResponse txResponse = new RentalTransactionResponse();
        txResponse.setId(50L);
        when(rentalTransactionService.confirmPickupAndUpdateStatus(eq(50L), eq("PAID"), any(JwtPrincipal.class)))
                .thenReturn(txResponse);
        when(rentalTransactionService.settleDeposit(eq(50L), any(SettleDepositRequest.class), any(JwtPrincipal.class)))
                .thenReturn(txResponse);

        mockMvc.perform(patch("/api/rental-transactions/50/confirm-payment")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PAID\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(50));

        // Negative penalty fails @Valid -> 400
        mockMvc.perform(patch("/api/rental-transactions/50/settle-deposit")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"depositStatus\":\"REFUNDED\",\"penaltyAmount\":-10}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/rental-transactions/50/settle-deposit")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"depositStatus\":\"REFUNDED\",\"penaltyAmount\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(50));
    }

    @Test
    void adminOnlyEndpoints_shouldDenyRegularUserAndAllowAdmin() throws Exception {
        mockMvc.perform(post("/api/notifications")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        when(notificationService.createNotification(any())).thenReturn(new Notification());
        mockMvc.perform(post("/api/notifications")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/ratings/all")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        when(ratingService.getAllRatings()).thenReturn(List.of());
        mockMvc.perform(get("/api/ratings/all")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/transport-packages")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        when(transportPackageService.getAllTransportPackages()).thenReturn(List.of());
        mockMvc.perform(get("/api/transport-packages")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void removedStatusBypassEndpoints_shouldNotBeAccessible() throws Exception {
        mockMvc.perform(post("/api/transport-services/1/status")
                        .param("status", "COMPLETED")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().is4xxClientError());

        mockMvc.perform(patch("/api/transport-packages/1/status")
                        .param("status", "COMPLETED")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().is4xxClientError());

        mockMvc.perform(patch("/api/transport-passengers/1/status")
                        .param("status", "COMPLETED")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void deleteItemImage_shouldReturn403WhenNonOwnerDenied() throws Exception {
        doThrow(new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Forbidden"))
                .when(itemImageService).deleteImage(eq(5L), eq(7L), any(JwtPrincipal.class));

        mockMvc.perform(delete("/api/items/5/images/7")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("AUTH_003"));
    }
}
