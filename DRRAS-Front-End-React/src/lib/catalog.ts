/** Values match the backend enums. Labels are for the screen; requests still send the code. */

const special: Record<string, string> = {
  NGO: "NGO",
  LKR: "LKR",
  USD: "USD",
  JCB: "JCB",
  AMEX: "American Express",
  GPS: "GPS",
  DEVICE_GPS: "Device GPS",
  UNASSESSED: "Not assessed",
};

export function label(code: string | null | undefined): string {
  if (!code) {
    return "—";
  }
  return special[code] ?? code
    .split("_")
    .map((word) => word.charAt(0) + word.slice(1).toLowerCase())
    .join(" ");
}

export function when(value?: string | null): string {
  if (!value) {
    return "—";
  }
  return value.replace("T", " ").slice(0, 16);
}

export const emergencyType = ["FLOOD", "LANDSLIDE", "EARTHQUAKE", "FIRE", "STORM", "TSUNAMI", "OTHER"] as const;
export const assistanceType = ["MEDICAL", "BASIC_NEEDS", "SHELTER", "EVACUATION", "RESCUE", "TRANSPORT", "OTHER"] as const;
export const victimCondition = ["STABLE", "INJURED", "CRITICAL", "DECEASED"] as const;
export const requestStatus = ["PENDING", "ASSIGNED", "IN_PROGRESS", "COMPLETED", "CANCELLED"] as const;
export const priorityLevel = ["LOW", "MEDIUM", "HIGH", "CRITICAL"] as const;
export const locationAccuracy = ["EXACT", "APPROXIMATE", "UNKNOWN", "DISASTER_AREA"] as const;
export const locationSource = ["DEVICE_GPS", "MANUAL_MAP"] as const;
export const locationChangeKind = ["INITIAL_CAPTURE", "STAFF_CORRECTION"] as const;
export const disasterStatus = ["UNVERIFIED", "ACTIVE", "CONTAINED", "RESOLVED", "DISMISSED"] as const;
export const disasterSeverity = ["LOW", "MEDIUM", "HIGH"] as const;
export const disasterEventType = ["REGISTERED", "UPDATED", "ACTIVATED", "CONTAINED", "RESOLVED", "DISMISSED", "REOPENED", "MIGRATED"] as const;
export const vulnerabilityLevel = ["LOW", "MEDIUM", "HIGH"] as const;
export const riskLevel = ["UNASSESSED", "LOW", "MEDIUM", "HIGH", "CRITICAL"] as const;
export const zoneRiskSource = ["CALCULATED", "MANUAL"] as const;
export const alertSeverity = ["LOW", "MEDIUM", "HIGH", "CRITICAL"] as const;
export const damageType = ["INFRASTRUCTURE", "HOUSING", "COMMERCIAL", "ROAD", "BRIDGE", "ELECTRICITY", "WATER_SUPPLY", "COMMUNICATION", "AGRICULTURE", "OTHER"] as const;
export const resourceType = ["FOOD", "WATER", "MEDICINE_KIT", "CLOTHES", "SHELTER_SUPPLIES", "HYGIENE_KIT", "FIRST_AID_KIT", "BLANKETS", "EMERGENCY_KIT", "OTHER"] as const;
export const aidPackageType = resourceType;
export const movementType = ["RECEIPT", "RESERVE", "RELEASE", "ALLOCATE", "ADJUST", "WRITE_OFF", "TRANSFER_OUT", "TRANSFER_IN", "RETURN"] as const;
export const reservationStatus = ["ACTIVE", "ALLOCATED", "CANCELLED"] as const;
export const teamType = ["MEDICAL", "FIRE_RESCUE", "POLICE", "MILITARY", "VOLUNTEER", "NGO"] as const;
export const rescueStatus = ["PENDING", "IN_PROGRESS", "COMPLETED", "FAILED"] as const;
export const teamPackageStatus = ["ASSIGNED", "COMPLETED", "CANCELLED"] as const;
export const shelterStatus = ["OPEN", "SUSPENDED", "CLOSED"] as const;
export const shelterEventType = ["REGISTERED", "UPDATED", "OPENED", "SUSPENDED", "CLOSED", "REOPENED", "MIGRATED"] as const;
export const shelterResidentStatus = ["CHECKED_IN", "CHECKED_OUT", "TRANSFERRED"] as const;
export const shelterResidentEventType = ["CHECKED_IN", "CHECKED_OUT", "TRANSFERRED"] as const;
export const householdType = ["FAMILY", "SINGLE_PERSON"] as const;
export const membershipRole = ["HEAD", "SPOUSE", "CHILD", "PARENT", "DEPENDENT", "GUARDIAN", "UNACCOMPANIED"] as const;
export const membershipReason = ["JOINED", "SEPARATED", "TEMPORARY_CARE", "REUNIFIED", "MOVED", "CORRECTION"] as const;
export const requestPersonRole = ["PRIMARY_CONTACT", "MEMBER"] as const;
export const verificationStatus = ["UNVERIFIED", "DETAILS_PENDING", "UNDER_VERIFICATION", "VERIFIED", "NEEDS_CORRECTION"] as const;
export const residencyClass = ["RESIDENT", "NON_RESIDENT", "UNKNOWN"] as const;
export const residencyContext = ["PERMANENT", "DISPLACED", "TOURIST", "TEMPORARY_WORKER", "STUDENT", "VISITING"] as const;
export const distributionStatus = ["ALLOCATED", "DISPATCHED", "DELIVERED", "CONFIRMED", "CANCELLED"] as const;
export const distributionEventType = ["ALLOCATED", "DISPATCHED", "DELIVERED", "CONFIRMED", "CANCELLED"] as const;
export const acknowledgementType = ["RECIPIENT", "OFFICER_AUTHORIZED"] as const;
export const handoverReason = ["NONE", "SHORTAGE", "DAMAGED", "RECIPIENT_REFUSED", "OTHER"] as const;
export const remainderDisposition = ["RETURN_TO_STOCK", "WRITE_OFF"] as const;
export const donationType = ["MONEY", "GOODS"] as const;
export const donationStatus = ["PENDING", "VERIFIED", "REJECTED"] as const;
export const donationEventType = ["REGISTERED", "VERIFIED", "REJECTED", "STOCK_RECEIVED"] as const;
export const paymentMethod = ["CASH", "CARD"] as const;
export const currencyType = ["LKR", "USD"] as const;
export const cardBrand = ["VISA", "MASTERCARD", "AMEX", "UNIONPAY", "JCB"] as const;
export const userRole = ["ADMIN", "OFFICER", "PUBLIC"] as const;
export const victimRequestEventType = ["CREATED", "STATUS_CHANGED", "LOCATION_CHANGED", "PERSON_LINKED"] as const;

export const nextDisasterStatus: Record<string, readonly string[]> = {
  UNVERIFIED: ["ACTIVE", "DISMISSED"],
  ACTIVE: ["CONTAINED", "RESOLVED"],
  CONTAINED: ["ACTIVE", "RESOLVED"],
  RESOLVED: ["ACTIVE"],
  DISMISSED: [],
};

export const nextRescueStatus: Record<string, readonly string[]> = {
  PENDING: ["IN_PROGRESS", "FAILED"],
  IN_PROGRESS: ["COMPLETED", "FAILED"],
  COMPLETED: [],
  FAILED: [],
};

export const nextShelterStatus: Record<string, readonly string[]> = {
  OPEN: ["SUSPENDED", "CLOSED"],
  SUSPENDED: ["OPEN", "CLOSED"],
  CLOSED: ["OPEN"],
};

export const nextRequestStatus: Record<string, readonly string[]> = {
  PENDING: ["ASSIGNED", "CANCELLED"],
  ASSIGNED: ["IN_PROGRESS", "CANCELLED"],
  IN_PROGRESS: ["COMPLETED", "CANCELLED"],
  COMPLETED: [],
  CANCELLED: [],
};
