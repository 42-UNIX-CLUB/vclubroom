package pt.vclubroom.identity.persistence;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pt.vclubroom.identity.domain.TwoFactor;

public interface TwoFactorRepository extends JpaRepository<TwoFactor, UUID> {

    /** Locked, so two codes checked at once can't both pass for the same step, or both miss the wrong-code count. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TwoFactor t where t.userId = :userId")
    Optional<TwoFactor> findForUpdate(@Param("userId") UUID userId);
}
