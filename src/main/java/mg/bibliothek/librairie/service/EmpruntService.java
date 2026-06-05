package mg.bibliothek.librairie.service;

import mg.bibliothek.librairie.exception.LivreIndisponibleException;
import mg.bibliothek.librairie.exception.ResourceNotFoundException;
import mg.bibliothek.librairie.model.dto.EmpruntDto;
import mg.bibliothek.librairie.model.dto.EmpruntRequest;
import mg.bibliothek.librairie.model.entity.*;
import mg.bibliothek.librairie.model.entity.Emprunt.StatutEmprunt;
import mg.bibliothek.librairie.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EmpruntService {

    private final EmpruntRepository empruntRepository;
    private final LivreRepository livreRepository;
    private final MembreRepository membreRepository;

    public EmpruntDto emprunter(EmpruntRequest request) {
        Livre livre = livreRepository.findById(request.getLivreId())
                .orElseThrow(() -> new ResourceNotFoundException("Livre", request.getLivreId()));

        if (!livre.isDisponible() || livre.getNombreExemplaires() <= 0) {
            throw new LivreIndisponibleException("Le livre '" + livre.getTitre() + "' n'est plus disponible");
        }

        Membre membre = membreRepository.findById(request.getMembreId())
                .orElseThrow(() -> new ResourceNotFoundException("Membre", request.getMembreId()));

        if (!membre.isActif()) {
            throw new IllegalStateException("Le membre n'est pas actif");
        }

        // Reduire le stock
        livre.setNombreExemplaires(livre.getNombreExemplaires() - 1);
        if (livre.getNombreExemplaires() == 0) {
            livre.setDisponible(false);
        }
        livreRepository.save(livre);

        Emprunt emprunt = Emprunt.builder()
                .livre(livre).membre(membre)
                .dateRetourPrevue(request.getDateRetourPrevue())
                .build();

        return toDto(empruntRepository.save(emprunt));
    }

    public EmpruntDto retourner(Long empruntId) {
        Emprunt emprunt = empruntRepository.findById(empruntId)
                .orElseThrow(() -> new ResourceNotFoundException("Emprunt", empruntId));

        if (emprunt.getStatut() == StatutEmprunt.RETOURNE) {
            throw new IllegalStateException("Ce livre a deja ete retourne");
        }

        emprunt.setDateRetourEffective(LocalDate.now());
        emprunt.setStatut(StatutEmprunt.RETOURNE);

        // Reintegrer le stock
        Livre livre = emprunt.getLivre();
        livre.setNombreExemplaires(livre.getNombreExemplaires() + 1);
        livre.setDisponible(true);
        livreRepository.save(livre);

        return toDto(empruntRepository.save(emprunt));
    }

    public List<EmpruntDto> findByMembre(Long membreId) {
        return empruntRepository.findByMembreId(membreId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<EmpruntDto> findEnRetard() {
        return empruntRepository.findEmpruntsEnRetard(LocalDate.now())
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<EmpruntDto> findAll() {
        return empruntRepository.findAll()
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    // Tache planifiee : marquer les emprunts en retard chaque matin
    @Scheduled(cron = "0 0 8 * * ?")
    public void marquerEmpruntsEnRetard() {
        List<Emprunt> enRetard = empruntRepository.findEmpruntsEnRetard(LocalDate.now());
        enRetard.forEach(e -> e.setStatut(StatutEmprunt.EN_RETARD));
        empruntRepository.saveAll(enRetard);
    }

    private EmpruntDto toDto(Emprunt e) {
        return EmpruntDto.builder()
                .id(e.getId())
                .livreId(e.getLivre().getId())
                .titreLivre(e.getLivre().getTitre())
                .membreId(e.getMembre().getId())
                .nomMembre(e.getMembre().getNom() + " " + e.getMembre().getPrenom())
                .dateEmprunt(e.getDateEmprunt())
                .dateRetourPrevue(e.getDateRetourPrevue())
                .dateRetourEffective(e.getDateRetourEffective())
                .statut(e.getStatut().name())
                .build();
    }
}
