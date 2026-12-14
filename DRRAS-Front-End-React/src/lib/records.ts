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
  return urgentFirst(data.content ?? []);
}

export function pageOf<T>(data: T[] | PageBody<T> | null | undefined): PageBody<T> | null {
  if (!data || Array.isArray(data)) {
    return null;
  }
  return data;
}
