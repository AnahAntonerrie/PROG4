package mg.bibliothek.librairie.service;

import mg.bibliothek.librairie.exception.LivreIndisponibleException;
import mg.bibliothek.librairie.exception.ResourceNotFoundException;
import mg.bibliothek.librairie.model.dto.EmpruntDto;
import mg.bibliothek.librairie.model.dto.EmpruntRequest;
import mg.bibliothek.librairie.model.entity.*;
import mg.bibliothek.librairie.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires - EmpruntService")
class EmpruntServiceTest {

    @Mock
    private EmpruntRepository empruntRepository;

    @Mock
    private LivreRepository livreRepository;

    @Mock
    private MembreRepository membreRepository;

    @InjectMocks
    private EmpruntService empruntService;

    private Livre livreDisponible;
    private Livre livreIndisponible;
    private Membre membreActif;

    @BeforeEach
    void setUp() {
        livreDisponible = Livre.builder()
                .id(1L).titre("Les Miserables").auteur("Victor Hugo")
                .isbn("978-00").disponible(true).nombreExemplaires(3).build();

        livreIndisponible = Livre.builder()
                .id(2L).titre("Livre Epuise").auteur("Auteur")
                .isbn("978-01").disponible(false).nombreExemplaires(0).build();

        membreActif = Membre.builder()
                .id(1L).nom("Rakoto").prenom("Jean")
                .email("rakoto@test.mg").actif(true).build();
    }

    @Test
    @DisplayName("emprunter - succes avec un livre disponible")
    void emprunter_shouldCreateEmprunt_whenLivreAvailable() {
        EmpruntRequest request = new EmpruntRequest(1L, 1L, LocalDate.now().plusDays(14));

        Emprunt empruntSaved = Emprunt.builder()
                .id(1L).livre(livreDisponible).membre(membreActif)
                .dateRetourPrevue(request.getDateRetourPrevue()).build();

        when(livreRepository.findById(1L)).thenReturn(Optional.of(livreDisponible));
        when(membreRepository.findById(1L)).thenReturn(Optional.of(membreActif));
        when(empruntRepository.save(any())).thenReturn(empruntSaved);

        EmpruntDto result = empruntService.emprunter(request);

        assertThat(result).isNotNull();
        assertThat(result.getTitreLivre()).isEqualTo("Les Miserables");
        assertThat(result.getNomMembre()).contains("Rakoto");
        verify(livreRepository).save(livreDisponible);
        verify(empruntRepository).save(any(Emprunt.class));
    }

    @Test
    @DisplayName("emprunter - echec si le livre est indisponible")
    void emprunter_shouldThrow_whenLivreIndisponible() {
        EmpruntRequest request = new EmpruntRequest(2L, 1L, LocalDate.now().plusDays(14));

        when(livreRepository.findById(2L)).thenReturn(Optional.of(livreIndisponible));

        assertThatThrownBy(() -> empruntService.emprunter(request))
                .isInstanceOf(LivreIndisponibleException.class)
                .hasMessageContaining("Livre Epuise");

        verify(empruntRepository, never()).save(any());
    }

    @Test
    @DisplayName("emprunter - echec si le livre est introuvable")
    void emprunter_shouldThrow_whenLivreNotFound() {
        EmpruntRequest request = new EmpruntRequest(99L, 1L, LocalDate.now().plusDays(7));

        when(livreRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> empruntService.emprunter(request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("retourner - decremente le stock et change le statut")
    void retourner_shouldUpdateEmprunt_andRestoreStock() {
        Emprunt emprunt = Emprunt.builder()
                .id(1L).livre(livreDisponible).membre(membreActif)
                .statut(Emprunt.StatutEmprunt.EN_COURS)
                .dateRetourPrevue(LocalDate.now().plusDays(14)).build();

        when(empruntRepository.findById(1L)).thenReturn(Optional.of(emprunt));
        when(empruntRepository.save(any())).thenReturn(emprunt);

        EmpruntDto result = empruntService.retourner(1L);

        assertThat(emprunt.getStatut()).isEqualTo(Emprunt.StatutEmprunt.RETOURNE);
        assertThat(emprunt.getDateRetourEffective()).isNotNull();
        assertThat(livreDisponible.getNombreExemplaires()).isEqualTo(4);
        verify(livreRepository).save(livreDisponible);
    }
}
