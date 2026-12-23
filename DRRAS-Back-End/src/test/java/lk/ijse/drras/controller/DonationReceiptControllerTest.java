package lk.ijse.drras.controller;

import lk.ijse.drras.controller.donation.DonationReceiptController;
import lk.ijse.drras.enums.document.DocumentType;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.GlobalExceptionHandler;
import lk.ijse.drras.service.document.GeneratedDocument;
import lk.ijse.drras.service.donation.DonationReceiptService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DonationReceiptControllerTest {

    private final DonationReceiptService receipts = mock(DonationReceiptService.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new DonationReceiptController(receipts))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void downloadReturnsThePdfAndFilename() throws Exception {
        UUID donationId = UUID.fromString("11111111-1111-4111-8111-111111111111");
        when(receipts.download(donationId)).thenReturn(new GeneratedDocument(
                DocumentType.DONATION_RECEIPT,
                "DRRAS-Donation-Receipt.pdf",
                "application/pdf",
                "%PDF-test".getBytes()));

        mockMvc.perform(get("/api/v1/donations/" + donationId + "/receipt"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        containsString("DRRAS-Donation-Receipt.pdf")))
                .andExpect(content().bytes("%PDF-test".getBytes()));
    }

    @Test
    void downloadKeepsTheExistingErrorContract() throws Exception {
        UUID donationId = UUID.fromString("11111111-1111-4111-8111-111111111111");
        when(receipts.download(donationId)).thenThrow(new CustomException("Donation not found"));

        mockMvc.perform(get("/api/v1/donations/" + donationId + "/receipt"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Donation not found"));
    }
}
