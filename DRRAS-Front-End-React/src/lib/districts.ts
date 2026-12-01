export const districts = [
  "Ampara",
  "Anuradhapura",
  "Badulla",
  "Batticaloa",
  "Colombo",
  "Galle",
  "Gampaha",
  "Hambantota",
  "Jaffna",
  "Kalutara",
  "Kandy",
  "Kegalle",
  "Kilinochchi",
  "Kurunegala",
  "Mannar",
  "Matale",
  "Matara",
  "Monaragala",
  "Mullaitivu",
  "Nuwara Eliya",
  "Polonnaruwa",
  "Puttalam",
  "Ratnapura",
  "Trincomalee",
  "Vavuniya",
] as const;

export const provinces = [
  "Central",
  "Eastern",
  "North Central",
  "North Western",
  "Northern",
  "Sabaragamuwa",
  "Southern",
  "Uva",
  "Western",
] as const;

type DistrictName = (typeof districts)[number];
type ProvinceName = (typeof provinces)[number];

type Anchor = {
  latitude: number;
  longitude: number;
  district: DistrictName;
  province: ProvinceName;
};

const anchors: Anchor[] = [
  { latitude: 6.9271, longitude: 79.8612, district: "Colombo", province: "Western" },
  { latitude: 6.856, longitude: 79.861, district: "Colombo", province: "Western" },
  { latitude: 6.773, longitude: 79.882, district: "Colombo", province: "Western" },
  { latitude: 7.091, longitude: 79.999, district: "Gampaha", province: "Western" },
  { latitude: 7.208, longitude: 79.836, district: "Gampaha", province: "Western" },
  { latitude: 6.585, longitude: 79.961, district: "Kalutara", province: "Western" },
  { latitude: 6.714, longitude: 79.903, district: "Kalutara", province: "Western" },
  { latitude: 7.291, longitude: 80.634, district: "Kandy", province: "Central" },
  { latitude: 7.164, longitude: 80.57, district: "Kandy", province: "Central" },
  { latitude: 7.468, longitude: 80.623, district: "Matale", province: "Central" },
  { latitude: 7.86, longitude: 80.649, district: "Matale", province: "Central" },
  { latitude: 6.95, longitude: 80.789, district: "Nuwara Eliya", province: "Central" },
  { latitude: 6.892, longitude: 80.596, district: "Nuwara Eliya", province: "Central" },
  { latitude: 6.033, longitude: 80.217, district: "Galle", province: "Southern" },
  { latitude: 6.141, longitude: 80.102, district: "Galle", province: "Southern" },
  { latitude: 5.974, longitude: 80.362, district: "Galle", province: "Southern" },
  { latitude: 5.955, longitude: 80.549, district: "Matara", province: "Southern" },
  { latitude: 5.974, longitude: 80.43, district: "Matara", province: "Southern" },
  { latitude: 6.124, longitude: 81.119, district: "Hambantota", province: "Southern" },
  { latitude: 6.024, longitude: 80.797, district: "Hambantota", province: "Southern" },
  { latitude: 6.279, longitude: 81.287, district: "Hambantota", province: "Southern" },
  { latitude: 9.661, longitude: 80.025, district: "Jaffna", province: "Northern" },
  { latitude: 9.381, longitude: 80.377, district: "Kilinochchi", province: "Northern" },
  { latitude: 8.981, longitude: 79.904, district: "Mannar", province: "Northern" },
  { latitude: 8.754, longitude: 80.498, district: "Vavuniya", province: "Northern" },
  { latitude: 9.267, longitude: 80.814, district: "Mullaitivu", province: "Northern" },
  { latitude: 8.587, longitude: 81.215, district: "Trincomalee", province: "Eastern" },
  { latitude: 7.717, longitude: 81.7, district: "Batticaloa", province: "Eastern" },
  { latitude: 7.291, longitude: 81.672, district: "Ampara", province: "Eastern" },
  { latitude: 7.409, longitude: 81.835, district: "Ampara", province: "Eastern" },
  { latitude: 7.486, longitude: 80.365, district: "Kurunegala", province: "North Western" },
  { latitude: 8.036, longitude: 79.828, district: "Puttalam", province: "North Western" },
  { latitude: 7.576, longitude: 79.795, district: "Puttalam", province: "North Western" },
  { latitude: 8.311, longitude: 80.404, district: "Anuradhapura", province: "North Central" },
  { latitude: 7.94, longitude: 81.019, district: "Polonnaruwa", province: "North Central" },
  { latitude: 6.993, longitude: 81.055, district: "Badulla", province: "Uva" },
  { latitude: 6.826, longitude: 80.986, district: "Badulla", province: "Uva" },
  { latitude: 6.873, longitude: 81.351, district: "Monaragala", province: "Uva" },
  { latitude: 6.683, longitude: 80.399, district: "Ratnapura", province: "Sabaragamuwa" },
  { latitude: 6.344, longitude: 80.849, district: "Ratnapura", province: "Sabaragamuwa" },
  { latitude: 7.251, longitude: 80.346, district: "Kegalle", province: "Sabaragamuwa" },
];

function distanceKm(latitude: number, longitude: number, anchor: Anchor): number {
  const toRadians = (value: number) => (value * Math.PI) / 180;
  const latitudeDelta = toRadians(anchor.latitude - latitude);
  const longitudeDelta = toRadians(anchor.longitude - longitude);
  const start = toRadians(latitude);
  const end = toRadians(anchor.latitude);
  const haversine = Math.sin(latitudeDelta / 2) ** 2
    + Math.cos(start) * Math.cos(end) * Math.sin(longitudeDelta / 2) ** 2;
  return 6371 * 2 * Math.atan2(Math.sqrt(haversine), Math.sqrt(1 - haversine));
}

export function placeFromPoint(latitude: number, longitude: number): { district: DistrictName; province: ProvinceName } | null {
  if (!Number.isFinite(latitude) || !Number.isFinite(longitude)) {
    return null;
  }
  let nearest = anchors[0];
  let nearestKm = distanceKm(latitude, longitude, nearest);
  for (const anchor of anchors.slice(1)) {
    const km = distanceKm(latitude, longitude, anchor);
    if (km < nearestKm) {
      nearest = anchor;
      nearestKm = km;
    }
  }
  if (nearestKm > 60) {
    return null;
  }
  return { district: nearest.district, province: nearest.province };
}
