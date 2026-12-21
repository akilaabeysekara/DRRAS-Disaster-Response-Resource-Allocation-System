package lk.ijse.drras.controller;

import lk.ijse.drras.controller.donation.DonationPaymentController;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.GlobalExceptionHandler;
import lk.ijse.drras.service.donation.DonationPaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DonationPaymentControllerTest {

    private final DonationPaymentService paymentService = mock(DonationPaymentService.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new DonationPaymentController(paymentService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void notifyAcceptsAFormPostAndReturnsOk() throws Exception {
        mockMvc.perform(post("/api/v1/donation-payments/payhere/notify")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("merchant_id", "1211149")
                        .param("order_id", "DRRASORDER1")
                        .param("payhere_amount", "1500.00")
                        .param("payhere_currency", "LKR")
                        .param("status_code", "2")
                        .param("md5sig", "ABC"))
                .andExpect(status().isOk());
        verify(paymentService).applyPayHereNotification(any());
    }

    @Test
    void notifyRejectsAnInvalidChecksumWithoutChangingTheHttpContract() throws Exception {
        doThrow(new CustomException("PayHere notification checksum is not valid"))
                .when(paymentService).applyPayHereNotification(any());

        mockMvc.perform(post("/api/v1/donation-payments/payhere/notify")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("merchant_id", "1211149")
                        .param("order_id", "DRRASORDER1")
                        .param("md5sig", "BAD"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void checkoutRejectsAnLkrAmountBelowFifty() throws Exception {
        doThrow(new CustomException("Minimum online donation amount is LKR 50.00."))
                .when(paymentService).startCardCheckout(any());

        mockMvc.perform(post("/api/v1/donation-payments/card")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":49.99,"currency":"LKR","address":"12 Temple Road","city":"Colombo","country":"Sri Lanka"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Minimum online donation amount is LKR 50.00."));
    }

    @Test
    void notifyRejectsJsonBecausePayHerePostsAForm() throws Exception {
        mockMvc.perform(post("/api/v1/donation-payments/payhere/notify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"order_id\":\"DRRASORDER1\"}"))
                .andExpect(status().isUnsupportedMediaType());
        verify(paymentService, never()).applyPayHereNotification(any());
    }
}
