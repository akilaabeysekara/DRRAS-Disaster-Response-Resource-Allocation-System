export type Severity = "High" | "Medium" | "Low";

export type RecentAlert = {
  id: number;
  title: string;
  description: string;
  time: string;
  severity: Severity;
};

export type RescueUpdate = {
  id: number;
  title: string;
  description: string;
  time: string;
};

export type DisasterLocation = {
  id: number;
  name: string;
  description: string;
  severity: Severity;
};