package lk.ijse.drras.util;

import lk.ijse.drras.exception.CustomException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

public final class PageRequests {

    public static final int MAX_SIZE = 100;
    public static final int DEFAULT_SIZE = 20;

    private PageRequests() {
    }

    public static boolean requested(Integer page, Integer size) {
        return page != null || size != null;
    }

    public static void rejectSort(String sort) {
        if (sort != null && !sort.isBlank()) {
            throw new CustomException("This collection has a fixed order");
        }
    }

    public static int[] window(Integer page, Integer size) {
        int pageNumber = page == null ? 0 : page;
        int pageSize = size == null ? DEFAULT_SIZE : size;
        if (pageNumber < 0) {
            throw new CustomException("Page cannot be negative");
        }
        if (pageSize < 1 || pageSize > MAX_SIZE) {
            throw new CustomException("Page size must be between 1 and 100");
        }
        return new int[]{pageNumber, pageSize};
    }

    public static Pageable of(Integer page, Integer size, String sort, Set<String> allowed, Sort defaultSort) {
        int[] window = window(page, size);
        Sort resolved = sort == null || sort.isBlank() ? defaultSort : parse(sort, allowed);
        return PageRequest.of(window[0], window[1], resolved);
    }

    private static Sort parse(String sort, Set<String> allowed) {
        String[] parts = sort.split(",");
        if (parts.length > 2) {
            throw new CustomException("Sort must be a single field");
        }
        String field = parts[0].trim();
        if (field.isEmpty() || allowed == null || !allowed.contains(field)) {
            throw new CustomException("Sort field is not allowed");
        }
        Sort.Direction direction = Sort.Direction.ASC;
        if (parts.length == 2) {
            String raw = parts[1].trim();
            if (!raw.equalsIgnoreCase("asc") && !raw.equalsIgnoreCase("desc")) {
                throw new CustomException("Sort direction must be asc or desc");
            }
            direction = Sort.Direction.fromString(raw);
        }
        return Sort.by(direction, field);
    }
}
