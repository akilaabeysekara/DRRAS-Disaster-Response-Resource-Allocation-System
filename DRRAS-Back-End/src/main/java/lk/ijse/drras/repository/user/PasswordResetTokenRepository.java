package lk.ijse.drras.repository.user;

import jakarta.persistence.LockModeType;
import lk.ijse.drras.entity.user.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update PasswordResetToken token
               set token.usedAt = :usedAt,
                   token.updatedAt = :usedAt
             where token.user.id = :userId
               and token.usedAt is null
            """)
    int consumeUnused(@Param("userId") UUID userId, @Param("usedAt") LocalDateTime usedAt);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update PasswordResetToken token
               set token.usedAt = :usedAt,
                   token.updatedAt = :usedAt
             where token.user.id = :userId
               and token.usedAt is null
               and token.id <> :keepId
            """)
    int consumeOtherUnused(@Param("userId") UUID userId,
                           @Param("keepId") UUID keepId,
                           @Param("usedAt") LocalDateTime usedAt);
}
