package lk.ijse.drras.dto.distribution;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lk.ijse.drras.enums.distribution.AcknowledgementType;
import lk.ijse.drras.enums.distribution.HandoverReason;
import lk.ijse.drras.enums.distribution.RemainderDisposition;
import lombok.Data;

import java.util.List;

@Data
public class HandoverConfirmDTO {

    @NotNull(message = "Acknowledgement is required")
    private AcknowledgementType acknowledgement;

    private String reason;

    private List<Line> lines;

    @Data
    public static class Line {
        @NotNull(message = "Reservation is required")
        private String reservationId;

        @NotNull(message = "Delivered quantity is required")
        @PositiveOrZero(message = "Delivered quantity cannot be negative")
        private Integer deliveredQuantity;

        @PositiveOrZero(message = "Returned quantity cannot be negative")
        private Integer returnedQuantity;

        @PositiveOrZero(message = "Written-off quantity cannot be negative")
        private Integer writtenOffQuantity;

        private RemainderDisposition remainder;
        private HandoverReason reason;
    }
}
