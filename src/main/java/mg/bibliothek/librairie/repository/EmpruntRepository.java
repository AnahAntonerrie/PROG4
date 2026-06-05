package mg.bibliothek.librairie.repository;

import mg.bibliothek.librairie.model.entity.Emprunt;
import mg.bibliothek.librairie.model.entity.Emprunt.StatutEmprunt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {
    List<Emprunt> findByMembreId(Long membreId);
    List<Emprunt> findByLivreId(Long livreId);
    List<Emprunt> findByStatut(StatutEmprunt statut);

    @Query("SELECT e FROM Emprunt e WHERE e.dateRetourPrevue < :today AND e.statut = 'EN_COURS'")
    List<Emprunt> findEmpruntsEnRetard(@Param("today") LocalDate today);

    boolean existsByMembreIdAndLivreIdAndStatut(Long membreId, Long livreId, StatutEmprunt statut);
}
