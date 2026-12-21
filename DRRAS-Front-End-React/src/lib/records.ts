import { urgentFirst } from "./urgency";

export type PageBody<T> = {
  content?: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
};

export function rowsOf<T>(data: T[] | PageBody<T> | null | undefined): T[] {
  if (!data) {
    return [];
  }
  if (Array.isArray(data)) {
    return urgentFirst(data);
  }
  if (typeof data === "object" && Array.isArray(data.content)) {
    return urgentFirst(data.content);
  }
  return [];
}

export function pageOf<T>(data: T[] | PageBody<T> | null | undefined): PageBody<T> | null {
  if (!data || Array.isArray(data) || typeof data !== "object") {
    return null;
  }
  return data;
}
