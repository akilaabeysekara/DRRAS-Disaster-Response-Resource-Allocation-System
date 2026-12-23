package lk.ijse.drras.enums.donation;

/**
 * Delivery state for one donation receipt. A null value means no attempt has been recorded.
 * {@link #SENDING} is stored before the mail transport is called so a repeated PayHere
 * notification cannot start a second send.
 */
public enum ReceiptEmailStatus {
    SENDING,
    SENT,
    FAILED,
    SKIPPED
}
