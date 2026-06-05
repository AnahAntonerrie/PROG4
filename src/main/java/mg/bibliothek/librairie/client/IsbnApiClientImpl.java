package mg.bibliothek.librairie.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mg.bibliothek.librairie.model.dto.LivreDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;

/**
 * Implementation du client HTTP pour enrichir les donnees livre via ISBN
 *
 * SECURITE - Pas de fuite de cle API:
 *   - La cle est chargee depuis les variables d'environnement (application.properties -> env vars)
 *   - Elle n'est JAMAIS ecrite en dur dans le code
 *   - Elle ne doit PAS apparaitre dans les commits Git
 *   - Voir .env.example pour la structure attendue
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class IsbnApiClientImpl implements IsbnApiClient {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    // La cle est injectee depuis les variables d'environnement - JAMAIS en dur
    @Value("${isbn.api.base-url:https://openlibrary.org}")
    private String baseUrl;

    @Override
    public Optional<LivreDto> fetchLivreByIsbn(String isbn) {
        try {
            String url = baseUrl + "/api/books?bibkeys=ISBN:" + isbn + "&format=json&jscmd=data";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return parseResponse(response.body(), isbn);
            }

            log.warn("ISBN API returned status {} for ISBN {}", response.statusCode(), isbn);
            return Optional.empty();

        } catch (Exception e) {
            log.error("Erreur lors de la recherche ISBN {}: {}", isbn, e.getMessage());
            return Optional.empty();
        }
    }

    private Optional<LivreDto> parseResponse(String body, String isbn) {
        try {
            JsonNode root = objectMapper.readTree(body);
            String key = "ISBN:" + isbn;
            if (!root.has(key)) return Optional.empty();

            JsonNode bookNode = root.get(key);
            String titre = bookNode.path("title").asText("Titre inconnu");
            String auteur = bookNode.path("authors").isArray() && bookNode.path("authors").size() > 0
                    ? bookNode.path("authors").get(0).path("name").asText("Auteur inconnu")
                    : "Auteur inconnu";

            LivreDto dto = LivreDto.builder()
                    .titre(titre).auteur(auteur).isbn(isbn)
                    .build();
            return Optional.of(dto);

        } catch (Exception e) {
            log.error("Erreur parsing reponse ISBN API: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
