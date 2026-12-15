package lk.ijse.drras.repository.shelter;

import java.util.UUID;

/**
 * Shelter and victim-request ids for a stay, read before any row lock.
 * A null request id is a walk-in.
 */
public record StayLocation(UUID shelterId, UUID requestId) {
}
