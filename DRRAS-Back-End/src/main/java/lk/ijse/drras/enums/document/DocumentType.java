package lk.ijse.drras.enums.document;

/**
 * Identifies a generated DRRAS document. Only {@link #DONATION_RECEIPT} is produced now.
 * The remaining types reserve names for later operational reports.
 */
public enum DocumentType {
    DONATION_RECEIPT,
    DISASTER_REPORT,
    VICTIM_REQUEST_REPORT,
    RESOURCE_INVENTORY_REPORT,
    RESCUE_MISSION_REPORT,
    SHELTER_REPORT,
    AID_DISTRIBUTION_REPORT,
    DONATION_SUMMARY
}
