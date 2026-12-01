import { districts, provinces } from "./districts";

export type MapAddress = {
  address: string;
  district: string;
  province: string;
};

type NominatimAddress = {
  house_number?: string;
  road?: string;
  pedestrian?: string;
  footway?: string;
  neighbourhood?: string;
  quarter?: string;
  suburb?: string;
  hamlet?: string;
  village?: string;
  city_district?: string;
  state_district?: string;
  county?: string;
  state?: string;
};

const localPlaceKeys = [
  "neighbourhood",
  "quarter",
  "suburb",
  "hamlet",
  "village",
  "city_district",
] as const;

export function matchAdminName(value: string | undefined, options: readonly string[]): string {
  if (!value) {
    return "";
  }
  const cleaned = value.replace(/\s+(district|province)$/i, "").trim();
  return options.find((option) => option.toLowerCase() === cleaned.toLowerCase()) ?? "";
}

export function formatMapAddress(parts: {
  road?: string;
  gramaNiladhari?: string;
  district?: string;
  province?: string;
}): string {
  const gramaNiladhari = parts.gramaNiladhari?.trim() ?? "";
  const namedDivision = gramaNiladhari
    ? (/\bGN\b/i.test(gramaNiladhari) ? gramaNiladhari : `${gramaNiladhari} GN`)
    : "";
  return [parts.road?.trim(), namedDivision, parts.district?.trim(), parts.province?.trim()]
    .filter((part): part is string => Boolean(part))
    .join(", ");
}

export function addressFromNominatim(body: { address?: NominatimAddress } | null): MapAddress {
  const address = body?.address;
  const district = matchAdminName(address?.state_district || address?.county, districts);
  const province = matchAdminName(address?.state, provinces);
  const roadName = address?.road || address?.pedestrian || address?.footway || "";
  const road = address?.house_number && roadName ? `${address.house_number} ${roadName}` : roadName;
  const gramaNiladhari = localPlaceKeys
    .map((key) => address?.[key]?.trim() ?? "")
    .find((name) => name && (!district || matchAdminName(name, districts) !== district)) ?? "";
  return {
    address: formatMapAddress({ road, gramaNiladhari, district, province }),
    district,
    province,
  };
}

export async function lookupMapAddress(latitude: number, longitude: number, signal?: AbortSignal): Promise<MapAddress> {
  const url = new URL("https://nominatim.openstreetmap.org/reverse");
  url.searchParams.set("lat", String(latitude));
  url.searchParams.set("lon", String(longitude));
  url.searchParams.set("format", "jsonv2");
  url.searchParams.set("addressdetails", "1");
  url.searchParams.set("zoom", "18");
  const response = await fetch(url, {
    signal,
    headers: { Accept: "application/json", "Accept-Language": "en" },
  });
  if (!response.ok) {
    throw new Error("The map address could not be read.");
  }
  const body = await response.json() as { address?: NominatimAddress; error?: string };
  if (body.error || !body.address) {
    throw new Error("The map address could not be read.");
  }
  return addressFromNominatim(body);
}
