package mg.bibliothek.librairie.service;

import mg.bibliothek.librairie.exception.ResourceNotFoundException;
import mg.bibliothek.librairie.model.dto.MembreDto;
import mg.bibliothek.librairie.model.entity.Membre;
import mg.bibliothek.librairie.repository.MembreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class MembreService {

    private final MembreRepository membreRepository;

    public List<MembreDto> findAll() {
        return membreRepository.findAll()
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public MembreDto findById(Long id) {
        return toDto(membreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Membre", id)));
    }

    public List<MembreDto> findActifs() {
        return membreRepository.findByActifTrue()
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public MembreDto creer(MembreDto dto) {
        if (membreRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email deja utilise: " + dto.getEmail());
        }
        return toDto(membreRepository.save(toEntity(dto)));
    }

    public MembreDto modifier(Long id, MembreDto dto) {
        Membre m = membreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Membre", id));
        m.setNom(dto.getNom());
        m.setPrenom(dto.getPrenom());
        m.setTelephone(dto.getTelephone());
        return toDto(membreRepository.save(m));
    }

    public void desactiver(Long id) {
        Membre m = membreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Membre", id));
        m.setActif(false);
        membreRepository.save(m);
    }

    private MembreDto toDto(Membre m) {
        return MembreDto.builder()
                .id(m.getId()).nom(m.getNom()).prenom(m.getPrenom())
                .email(m.getEmail()).telephone(m.getTelephone())
                .dateInscription(m.getDateInscription()).actif(m.isActif())
                .build();
    }

    private Membre toEntity(MembreDto dto) {
        return Membre.builder()
                .nom(dto.getNom()).prenom(dto.getPrenom())
                .email(dto.getEmail()).telephone(dto.getTelephone())
                .build();
    }
}
