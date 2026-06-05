package mg.bibliothek.librairie.repository;

import mg.bibliothek.librairie.model.entity.Membre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface MembreRepository extends JpaRepository<Membre, Long> {
    Optional<Membre> findByEmail(String email);
    List<Membre> findByActifTrue();
    boolean existsByEmail(String email);
}
