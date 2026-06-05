package mg.bibliothek.librairie.service;

import mg.bibliothek.librairie.exception.ResourceNotFoundException;
import mg.bibliothek.librairie.model.dto.LivreDto;
import mg.bibliothek.librairie.model.entity.Livre;
import mg.bibliothek.librairie.repository.LivreRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires - LivreService")
class LivreServiceTest {

    @Mock
    private LivreRepository livreRepository;

    @InjectMocks
    private LivreService livreService;

    private Livre livreSample;

    @BeforeEach
    void setUp() {
        livreSample = Livre.builder()
                .id(1L).titre("Les Miserables").auteur("Victor Hugo")
                .isbn("978-2-07-040850-4").disponible(true).nombreExemplaires(3)
                .build();
    }

    @Test
    @DisplayName("findById - succes: retourne le livre correspondant")
    void findById_shouldReturnLivreDto_whenExists() {
        when(livreRepository.findById(1L)).thenReturn(Optional.of(livreSample));

        LivreDto result = livreService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getTitre()).isEqualTo("Les Miserables");
        assertThat(result.getAuteur()).isEqualTo("Victor Hugo");
        verify(livreRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("findById - echec: leve ResourceNotFoundException si absent")
    void findById_shouldThrowException_whenNotFound() {
        when(livreRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> livreService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(livreRepository).findById(99L);
    }

    @Test
    @DisplayName("creer - succes: sauvegarde et retourne le nouveau livre")
    void creer_shouldSaveAndReturnLivreDto() {
        LivreDto dto = LivreDto.builder()
                .titre("Nouveau Livre").auteur("Auteur Test")
                .isbn("978-0-000-00000-1").nombreExemplaires(2)
                .build();

        when(livreRepository.save(any(Livre.class))).thenReturn(livreSample);

        LivreDto result = livreService.creer(dto);

        assertThat(result).isNotNull();
        verify(livreRepository, times(1)).save(any(Livre.class));
    }

    @Test
    @DisplayName("findAll - retourne la liste complete des livres")
    void findAll_shouldReturnAllLivres() {
        Livre livre2 = Livre.builder().id(2L).titre("Le Petit Prince")
                .auteur("Saint-Exupery").isbn("978-2-222").disponible(true).nombreExemplaires(1).build();

        when(livreRepository.findAll()).thenReturn(List.of(livreSample, livre2));

        List<LivreDto> result = livreService.findAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(LivreDto::getTitre)
                .containsExactlyInAnyOrder("Les Miserables", "Le Petit Prince");
    }

    @Test
    @DisplayName("supprimer - succes si le livre existe")
    void supprimer_shouldDeleteLivre_whenExists() {
        when(livreRepository.existsById(1L)).thenReturn(true);

        livreService.supprimer(1L);

        verify(livreRepository).deleteById(1L);
    }

    @Test
    @DisplayName("supprimer - echec si le livre n'existe pas")
    void supprimer_shouldThrow_whenNotFound() {
        when(livreRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> livreService.supprimer(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(livreRepository, never()).deleteById(any());
    }
}
