package mg.bibliothek.librairie.repository;

import mg.bibliothek.librairie.model.entity.Livre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LivreRepository extends JpaRepository<Livre, Long> {
    Optional<Livre> findByIsbn(String isbn);
    List<Livre> findByDisponibleTrue();
    List<Livre> findByAuteurContainingIgnoreCase(String auteur);
    List<Livre> findByTitreContainingIgnoreCase(String titre);

    @Query("SELECT l FROM Livre l WHERE l.disponible = true AND l.nombreExemplaires > 0")
    List<Livre> findLivresDisponibles();
}
