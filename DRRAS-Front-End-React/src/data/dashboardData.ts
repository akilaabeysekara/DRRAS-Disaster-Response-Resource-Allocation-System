import type {
  RecentAlert,
  RescueUpdate,
  DisasterLocation,
} from "../types/dashboard";

export const recentAlerts: RecentAlert[] = [
  {
    id: 1,
    title: "Evacuation extended to Payagala area",
    description: "Emergency evacuation notification",
    time: "03:29 PM",
    severity: "High",
  },
  {
    id: 2,
    title: "High tide alert: 3PM today",
    description: "High tide monitoring notification",
    time: "03:29 PM",
    severity: "High",
  },
  {
    id: 3,
    title: "High tide alert: 3PM today",
    description: "High tide monitoring notification",
    time: "03:28 PM",
    severity: "High",
  },
  {
    id: 4,
    title: "High tide alert: 3PM today",
    description: "High tide monitoring notification",
    time: "03:27 PM",
    severity: "High",
  },
  {
    id: 5,
    title: "High tide alert: 3PM today",
    description: "High tide monitoring notification",
    time: "03:26 PM",
    severity: "High",
  },
  {
    id: 6,
    title: "Flood warning issued",
    description: "Flood warning notification",
    time: "03:20 PM",
    severity: "High",
  },
];

export const rescueUpdates: RescueUpdate[] = [
  {
    id: 1,
    title: "Rescue team deployed to Waskaduwa coastal belt",
    description: "Emergency response operation",
    time: "03:29 PM",
  },
  {
    id: 2,
    title: "Rescue team deployed to Waskaduwa coastal belt",
    description: "Emergency response operation",
    time: "03:29 PM",
  },
  {
    id: 3,
    title: "Rescue team deployed to Waskaduwa coastal belt",
    description: "Emergency response operation",
    time: "03:28 PM",
  },
  {
    id: 4,
    title: "Rescue team deployed to Waskaduwa coastal belt",
    description: "Emergency response operation",
    time: "03:27 PM",
  },
  {
    id: 5,
    title: "Rescue team deployed to Katukurunda zone",
    description: "Emergency response operation",
    time: "03:26 PM",
  },
  {
    id: 6,
    title: "Medical support deployed to affected area",
    description: "Medical assistance operation",
    time: "03:20 PM",
  },
];

export const locations: DisasterLocation[] = [
  {
    id: 1,
    name: "Kalutara North",
    description: "Severe flooding",
    severity: "High",
  },
  {
    id: 2,
    name: "Matugama",
    description: "River overflow",
    severity: "High",
  },
  {
    id: 3,
    name: "Panadura",
    description: "Urban inundation",
    severity: "High",
  },
  {
    id: 4,
    name: "Agalawatta",
    description: "Landslide risk",
    severity: "High",
  },
  {
    id: 5,
    name: "Beruwala",
    description: "Waterlogging",
    severity: "Medium",
  },
  {
    id: 6,
    name: "Wadduwa",
    description: "Coastal flooding",
    severity: "Medium",
  },
  {
    id: 7,
    name: "Horana",
    description: "Road flooding",
    severity: "Low",
  },
];