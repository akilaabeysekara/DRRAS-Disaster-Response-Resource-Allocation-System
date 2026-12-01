package lk.ijse.drras.util;

import lk.ijse.drras.exception.CustomException;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PageRequestsTest {

    @Test
    void omittedParametersAreNotAPageRequest() {
        assertThat(PageRequests.requested(null, null)).isFalse();
        assertThat(PageRequests.requested(0, null)).isTrue();
        assertThat(PageRequests.requested(null, 20)).isTrue();
    }

    @Test
    void sortIsLimitedToTheAllowListAndSizeIsCapped() {
        Pageable pageable = PageRequests.of(1, 20, "name,desc", SortFields.RESOURCE, SortFields.ID);

        assertThat(pageable.getPageNumber()).isEqualTo(1);
        assertThat(pageable.getPageSize()).isEqualTo(20);
        assertThat(pageable.getSort().getOrderFor("name").getDirection()).isEqualTo(Sort.Direction.DESC);

        Pageable defaults = PageRequests.of(null, null, null, SortFields.RESOURCE, SortFields.ID);
        assertThat(defaults.getPageNumber()).isZero();
        assertThat(defaults.getPageSize()).isEqualTo(PageRequests.DEFAULT_SIZE);
        assertThat(defaults.getSort().getOrderFor("id").getDirection()).isEqualTo(Sort.Direction.ASC);

        assertThatThrownBy(() -> PageRequests.of(0, 101, null, Set.of("id"), SortFields.ID))
                .isInstanceOf(CustomException.class)
                .hasMessage("Page size must be between 1 and 100");
        assertThatThrownBy(() -> PageRequests.of(-1, 10, null, Set.of("id"), SortFields.ID))
                .isInstanceOf(CustomException.class)
                .hasMessage("Page cannot be negative");
        assertThatThrownBy(() -> PageRequests.of(0, 10, "password", Set.of("id"), SortFields.ID))
                .isInstanceOf(CustomException.class)
                .hasMessage("Sort field is not allowed");
        assertThatThrownBy(() -> PageRequests.rejectSort("id"))
                .isInstanceOf(CustomException.class)
                .hasMessage("This collection has a fixed order");
    }

    @Test
    void sliceKeepsTheExistingOrder() {
        PageResponse<String> page = PageResponse.slice(List.of("a", "b", "c"), 1, 2);

        assertThat(page.getContent()).containsExactly("c");
        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getTotalPages()).isEqualTo(2);
        assertThat(page.isFirst()).isFalse();
        assertThat(page.isLast()).isTrue();
    }
}
