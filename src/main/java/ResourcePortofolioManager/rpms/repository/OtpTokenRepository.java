package ResourcePortofolioManager.rpms.repository;

import ResourcePortofolioManager.rpms.models.entity.OtpToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OtpTokenRepository extends JpaRepository<OtpToken, UUID> {
    Optional<OtpToken> findTopByEmailOrderByExpiresAtDesc(String email);
}