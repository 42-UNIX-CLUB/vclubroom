package pt.vclubroom.identity.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pt.vclubroom.identity.domain.RecoveryCode;

public interface RecoveryCodeRepository extends JpaRepository<RecoveryCode, UUID> {

    @Query("select c from RecoveryCode c where c.userId = :userId and c.codeHash = :hash and c.usedAt is null")
    Optional<RecoveryCode> findUnused(@Param("userId") UUID userId, @Param("hash") String hash);

    @Query("select count(c) from RecoveryCode c where c.userId = :userId and c.usedAt is null")
    int countUnused(@Param("userId") UUID userId);

    @Modifying
    @Query("delete from RecoveryCode c where c.userId = :userId")
    void deleteAllOf(@Param("userId") UUID userId);
}
