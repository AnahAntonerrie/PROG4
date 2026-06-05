package mg.bibliothek.librairie.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import mg.bibliothek.librairie.exception.ResourceNotFoundException;
import mg.bibliothek.librairie.model.dto.LivreDto;
import mg.bibliothek.librairie.service.LivreService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LivreController.class)
@DisplayName("Tests d'integration - LivreController")
class LivreControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LivreService livreService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /api/livres - retourne 200 avec la liste des livres")
    void findAll_shouldReturn200WithList() throws Exception {
        LivreDto livre1 = LivreDto.builder().id(1L).titre("Les Miserables").auteur("Hugo").isbn("111").build();
        LivreDto livre2 = LivreDto.builder().id(2L).titre("Le Petit Prince").auteur("Saint-Ex").isbn("222").build();

        when(livreService.findAll()).thenReturn(List.of(livre1, livre2));

        mockMvc.perform(get("/api/livres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].titre").value("Les Miserables"));
    }

    @Test
    @DisplayName("GET /api/livres/{id} - retourne 404 si introuvable")
    void findById_shouldReturn404_whenNotFound() throws Exception {
        when(livreService.findById(99L)).thenThrow(new ResourceNotFoundException("Livre", 99L));

        mockMvc.perform(get("/api/livres/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/livres - retourne 201 avec le livre cree")
    void creer_shouldReturn201_whenValid() throws Exception {
        LivreDto dto = LivreDto.builder().titre("Nouveau").auteur("Auteur").isbn("999").build();
        LivreDto saved = LivreDto.builder().id(10L).titre("Nouveau").auteur("Auteur").isbn("999").build();

        when(livreService.creer(any())).thenReturn(saved);

        mockMvc.perform(post("/api/livres")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    @DisplayName("DELETE /api/livres/{id} - retourne 204 si supprime")
    void supprimer_shouldReturn204() throws Exception {
        doNothing().when(livreService).supprimer(1L);

        mockMvc.perform(delete("/api/livres/1"))
                .andExpect(status().isNoContent());
    }
}
