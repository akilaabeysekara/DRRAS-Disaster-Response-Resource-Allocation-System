package lk.ijse.drras.controller;

import lk.ijse.drras.util.PageRequests;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

public final class Pages {

    private Pages() {
    }

    public static <T> Object list(
            Integer page,
            Integer size,
            String sort,
            Set<String> allowed,
            Sort defaultSort,
            Supplier<List<T>> all,
            Function<Pageable, PageResponse<T>> paged
    ) {
        if (!PageRequests.requested(page, size)) {
            return all.get();
        }
        return paged.apply(PageRequests.of(page, size, sort, allowed, defaultSort));
    }

    public static <T> Object fixed(Integer page, Integer size, String sort, Supplier<List<T>> all) {
        if (!PageRequests.requested(page, size)) {
            return all.get();
        }
        PageRequests.rejectSort(sort);
        int[] window = PageRequests.window(page, size);
        return PageResponse.slice(all.get(), window[0], window[1]);
    }
}
