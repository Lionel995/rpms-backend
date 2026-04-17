package ResourcePortofolioManager.rpms.repository;

import ResourcePortofolioManager.rpms.models.entity.Division;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DivisionRepository extends JpaRepository<Division, UUID> {
    Optional<Division> findByName(String name);
}