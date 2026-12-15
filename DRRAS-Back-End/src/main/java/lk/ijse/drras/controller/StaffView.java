package lk.ijse.drras.controller;

import lk.ijse.drras.security.StaffAccess;
import lk.ijse.drras.util.PageResponse;

import java.util.List;
import java.util.function.Function;

public final class StaffView {

    private StaffView() {
    }

    public static <T, P> Object one(T full, Function<T, P> toPublic) {
        if (full == null || StaffAccess.isStaff()) {
            return full;
        }
        return toPublic.apply(full);
    }

    public static <T, P> Object list(List<T> full, Function<T, P> toPublic) {
        if (full == null || StaffAccess.isStaff()) {
            return full;
        }
        return full.stream().map(toPublic).toList();
    }

    @SuppressWarnings("unchecked")
    public static <T, P> Object redact(Object body, Function<T, P> toPublic) {
        if (body == null || StaffAccess.isStaff()) {
            return body;
        }
        if (body instanceof PageResponse<?> page) {
            return ((PageResponse<T>) page).map(toPublic);
        }
        if (body instanceof List<?> rows) {
            return ((List<T>) rows).stream().map(toPublic).toList();
        }
        return body;
    }
}
