export type EmergencyContact = {
  number: string;
  tel: string;
  service: string;
  tone: "red" | "blue" | "green" | "amber";
};

/** Short codes published by the named services. Checked against dmc.gov.lk, police.lk, and 1990.lk. */
export const emergencyContacts: EmergencyContact[] = [
  { number: "117", tel: "tel:117", service: "Disaster Management Centre (DMC)", tone: "red" },
  { number: "119", tel: "tel:119", service: "Sri Lanka Police (Emergency)", tone: "blue" },
  { number: "1990", tel: "tel:1990", service: "Suwa Seriya ambulance", tone: "green" },
];

export const fireContact: EmergencyContact = {
  number: "110",
  tel: "tel:110",
  service: "Fire and rescue",
  tone: "amber",
};

export const dmcLines = [
  { label: "DMC general", tel: "tel:+94112136136", display: "011 213 6136" },
  { label: "Emergency Operations Centre", tel: "tel:+94112136222", display: "011 213 6222" },
  { label: "Emergency Operations Centre", tel: "tel:+94112670002", display: "011 267 0002" },
];
