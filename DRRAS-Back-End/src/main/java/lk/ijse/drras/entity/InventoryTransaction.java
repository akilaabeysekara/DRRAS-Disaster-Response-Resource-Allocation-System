package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lk.ijse.drras.enums.InventoryTransactionType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class InventoryTransaction extends BaseEntity {

    @Id
    private String id; // ITX00001

    @ManyToOne(fetch = FetchType.LAZY)
    private Inventory inventory;

    private Integer quantity;

    @Enumerated(EnumType.STRING)
    private InventoryTransactionType type;

    private String referenceId;

    private String notes;

    private LocalDateTime transactionTime;

}