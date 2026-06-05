package mg.bibliothek.librairie.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import mg.bibliothek.librairie.model.dto.LivreDto;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.http.*;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests avec Mockito du HTTP Client Java (java.net.http.HttpClient)
 * Demonstre le mocking complet du HttpClient sans appels reseau reels
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires - IsbnApiClient (mock HttpClient)")
class IsbnApiClientTest {

    // Mock du HttpClient - aucun appel reseau reel
    @Mock
    private HttpClient httpClient;

    @Mock
    private HttpResponse<String> httpResponse;

    private IsbnApiClientImpl isbnApiClient;

    @BeforeEach
    void setUp() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        isbnApiClient = new IsbnApiClientImpl(httpClient, mapper);
        // Injection manuelle de l'URL de base pour les tests
        org.springframework.test.util.ReflectionTestUtils.setField(
                isbnApiClient, "baseUrl", "https://openlibrary.org"
        );
    }

    @Test
    @DisplayName("fetchLivreByIsbn - succes: retourne un LivreDto avec les donnees parsees")
    void fetchLivreByIsbn_shouldReturnLivreDto_whenApiReturnsData() throws IOException, InterruptedException {
        String isbn = "9782070408504";
        String mockResponseBody = """
            {
              "ISBN:9782070408504": {
                "title": "Les Miserables",
                "authors": [{"name": "Victor Hugo"}]
              }
            }
            """;

        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn(mockResponseBody);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(httpResponse);

        Optional<LivreDto> result = isbnApiClient.fetchLivreByIsbn(isbn);

        assertThat(result).isPresent();
        assertThat(result.get().getTitre()).isEqualTo("Les Miserables");
        assertThat(result.get().getAuteur()).isEqualTo("Victor Hugo");
        assertThat(result.get().getIsbn()).isEqualTo(isbn);

        verify(httpClient, times(1)).send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
    }

    @Test
    @DisplayName("fetchLivreByIsbn - retourne Optional.empty si statut != 200")
    void fetchLivreByIsbn_shouldReturnEmpty_whenApiReturnsNon200() throws IOException, InterruptedException {
        when(httpResponse.statusCode()).thenReturn(404);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(httpResponse);

        Optional<LivreDto> result = isbnApiClient.fetchLivreByIsbn("isbn-invalide");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("fetchLivreByIsbn - retourne Optional.empty si ISBN absent dans la reponse")
    void fetchLivreByIsbn_shouldReturnEmpty_whenIsbnNotInResponse() throws IOException, InterruptedException {
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn("{}");
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(httpResponse);

        Optional<LivreDto> result = isbnApiClient.fetchLivreByIsbn("isbn-absent");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("fetchLivreByIsbn - retourne Optional.empty si IOException (reseau)")
    void fetchLivreByIsbn_shouldReturnEmpty_whenNetworkError() throws IOException, InterruptedException {
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new IOException("Connexion refusee"));

        Optional<LivreDto> result = isbnApiClient.fetchLivreByIsbn("isbn-test");

        assertThat(result).isEmpty();
        // Pas d'exception propagee - comportement gracieux
    }

    @Test
    @DisplayName("fetchLivreByIsbn - construit la requete avec l'ISBN correct dans l'URL")
    void fetchLivreByIsbn_shouldBuildCorrectUrl() throws IOException, InterruptedException {
        String isbn = "9780000000001";
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn("{}");
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(httpResponse);

        isbnApiClient.fetchLivreByIsbn(isbn);

        // Capture la requete envoyee et verifie l'URL
        ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
        verify(httpClient).send(requestCaptor.capture(), any());
        String uri = requestCaptor.getValue().uri().toString();

        assertThat(uri).contains(isbn);
        assertThat(uri).contains("openlibrary.org");
    }
}
