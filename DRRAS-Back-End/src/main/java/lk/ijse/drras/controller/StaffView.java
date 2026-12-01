package lk.ijse.drras.controller;

import lk.ijse.drras.security.StaffAccess;

import java.util.List;
import java.util.function.Function;

final class StaffView {

    private StaffView() {
    }

    static <T, P> Object one(T full, Function<T, P> toPublic) {
        if (full == null || StaffAccess.isStaff()) {
            return full;
        }
        return toPublic.apply(full);
    }

    static <T, P> Object list(List<T> full, Function<T, P> toPublic) {
        if (full == null || StaffAccess.isStaff()) {
            return full;
        }
        return full.stream().map(toPublic).toList();
    }
}
