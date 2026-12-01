package lk.ijse.drras.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {

    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;

    public static <E, D> PageResponse<D> of(Page<E> page, Function<E, D> mapper) {
        return new PageResponse<>(
                page.getContent().stream().map(mapper).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }

    public static <T> PageResponse<T> slice(List<T> all, int page, int size) {
        List<T> source = all == null ? List.of() : all;
        int from = Math.min(page * size, source.size());
        int to = Math.min(from + size, source.size());
        int totalPages = source.isEmpty() ? 0 : (int) Math.ceil(source.size() / (double) size);
        return new PageResponse<>(
                List.copyOf(source.subList(from, to)),
                page,
                size,
                source.size(),
                totalPages,
                page == 0,
                to >= source.size()
        );
    }

    public <R> PageResponse<R> map(Function<T, R> mapper) {
        List<T> rows = content == null ? List.of() : content;
        return new PageResponse<>(
                rows.stream().map(mapper).toList(),
                page,
                size,
                totalElements,
                totalPages,
                first,
                last
        );
    }
}
