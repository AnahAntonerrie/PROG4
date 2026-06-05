package mg.bibliothek.librairie.client;

import mg.bibliothek.librairie.model.dto.LivreDto;
import java.util.Optional;

/**
 * Interface du client HTTP pour l'API externe ISBN
 * Facilite le mock dans les tests (Mockito)
 */
public interface IsbnApiClient {
    Optional<LivreDto> fetchLivreByIsbn(String isbn);
}
