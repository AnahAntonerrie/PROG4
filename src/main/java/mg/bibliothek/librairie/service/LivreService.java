package mg.bibliothek.librairie.service;

import mg.bibliothek.librairie.exception.ResourceNotFoundException;
import mg.bibliothek.librairie.model.dto.LivreDto;
import mg.bibliothek.librairie.model.entity.Livre;
import mg.bibliothek.librairie.repository.LivreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class LivreService {

    private final LivreRepository livreRepository;

    public List<LivreDto> findAll() {
        return livreRepository.findAll()
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public LivreDto findById(Long id) {
        return toDto(livreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livre", id)));
    }

    public List<LivreDto> findDisponibles() {
        return livreRepository.findLivresDisponibles()
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<LivreDto> rechercherParTitre(String titre) {
        return livreRepository.findByTitreContainingIgnoreCase(titre)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<LivreDto> rechercherParAuteur(String auteur) {
        return livreRepository.findByAuteurContainingIgnoreCase(auteur)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public LivreDto creer(LivreDto dto) {
        Livre livre = toEntity(dto);
        return toDto(livreRepository.save(livre));
    }

    public LivreDto modifier(Long id, LivreDto dto) {
        Livre existant = livreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livre", id));
        existant.setTitre(dto.getTitre());
        existant.setAuteur(dto.getAuteur());
        existant.setIsbn(dto.getIsbn());
        existant.setGenre(dto.getGenre());
        existant.setDatePublication(dto.getDatePublication());
        existant.setNombreExemplaires(dto.getNombreExemplaires());
        return toDto(livreRepository.save(existant));
    }

    public void supprimer(Long id) {
        if (!livreRepository.existsById(id)) {
            throw new ResourceNotFoundException("Livre", id);
        }
        livreRepository.deleteById(id);
    }

    private LivreDto toDto(Livre l) {
        return LivreDto.builder()
                .id(l.getId()).titre(l.getTitre()).auteur(l.getAuteur())
                .isbn(l.getIsbn()).genre(l.getGenre())
                .datePublication(l.getDatePublication())
                .disponible(l.isDisponible())
                .nombreExemplaires(l.getNombreExemplaires())
                .build();
    }

    private Livre toEntity(LivreDto dto) {
        return Livre.builder()
                .titre(dto.getTitre()).auteur(dto.getAuteur())
                .isbn(dto.getIsbn()).genre(dto.getGenre())
                .datePublication(dto.getDatePublication())
                .nombreExemplaires(dto.getNombreExemplaires())
                .build();
    }
}
