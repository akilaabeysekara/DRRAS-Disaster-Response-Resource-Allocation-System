package lk.ijse.drras.entity.inventory;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.enums.inventory.InventoryTransactionType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class InventoryTransaction extends BaseEntity {

    @Id
    private String id;

    // Inventory record affected
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Inventory inventory;

    // Quantity moved in this transaction
    @Column(nullable = false)
    private Integer quantity;

    // Type of transaction (STOCK_IN, STOCK_OUT, etc.)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InventoryTransactionType type;

    // Reference entity (Donation ID, Allocation ID, etc.)
    private String referenceId;

    // Optional notes
    @Column(columnDefinition = "TEXT")
    private String notes;

    // Actual time the stock movement occurred
    @Column(nullable = false)
    private LocalDateTime transactionTime = LocalDateTime.now();
}