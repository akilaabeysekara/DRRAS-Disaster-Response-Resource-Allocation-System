package lk.ijse.drras.service.distribution.impl;

import lk.ijse.drras.dto.distribution.HandoverConfirmDTO;
import lk.ijse.drras.entity.inventory.ResourceReservation;
import lk.ijse.drras.enums.distribution.HandoverReason;
import lk.ijse.drras.enums.distribution.RemainderDisposition;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.service.distribution.impl.AidDistributionServiceImpl;
import lk.ijse.drras.service.distribution.impl.AidDistributionServiceImpl.Settlement;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HandoverSettlementTest {

    @Test
    void oneLineCanReturnStockAndWriteOffTheRest() {
        Settlement settlement = AidDistributionServiceImpl.settlement(reserved(5), line(3, 1, 1, HandoverReason.DAMAGED));

        assertThat(settlement.planned()).isEqualTo(5);
        assertThat(settlement.delivered()).isEqualTo(3);
        assertThat(settlement.returned()).isEqualTo(1);
        assertThat(settlement.writtenOff()).isEqualTo(1);
        assertThat(settlement.reason()).isEqualTo(HandoverReason.DAMAGED);
    }

    @Test
    void aSingleRemainderDispositionStillAccountsForTheWholeRemainder() {
        HandoverConfirmDTO.Line line = new HandoverConfirmDTO.Line();
        line.setDeliveredQuantity(3);
        line.setRemainder(RemainderDisposition.RETURN_TO_STOCK);
        line.setReason(HandoverReason.SHORTAGE);

        Settlement settlement = AidDistributionServiceImpl.settlement(reserved(5), line);

        assertThat(settlement.returned()).isEqualTo(2);
        assertThat(settlement.writtenOff()).isZero();
        assertThat(settlement.reason()).isEqualTo(HandoverReason.SHORTAGE);
    }

    @Test
    void explicitQuantitiesMustMatchTheReservationAndCannotAlsoNameADisposition() {
        assertThatThrownBy(() -> AidDistributionServiceImpl.settlement(reserved(5), line(3, 1, 0, null)))
                .isInstanceOf(CustomException.class)
                .hasMessage("Handover quantities must account for the reserved quantity");

        HandoverConfirmDTO.Line both = line(3, 1, 1, HandoverReason.DAMAGED);
        both.setRemainder(RemainderDisposition.WRITE_OFF);
        assertThatThrownBy(() -> AidDistributionServiceImpl.settlement(reserved(5), both))
                .isInstanceOf(CustomException.class)
                .hasMessage("Specify either a remainder disposition or separate returned and written-off quantities");
    }

    private static ResourceReservation reserved(int quantity) {
        ResourceReservation reservation = new ResourceReservation();
        reservation.setQuantity(quantity);
        return reservation;
    }

    private static HandoverConfirmDTO.Line line(int delivered, int returned, int writtenOff, HandoverReason reason) {
        HandoverConfirmDTO.Line line = new HandoverConfirmDTO.Line();
        line.setDeliveredQuantity(delivered);
        line.setReturnedQuantity(returned);
        line.setWrittenOffQuantity(writtenOff);
        line.setReason(reason);
        return line;
    }
}
