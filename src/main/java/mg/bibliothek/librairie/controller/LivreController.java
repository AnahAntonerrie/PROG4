package mg.bibliothek.librairie.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import mg.bibliothek.librairie.model.dto.LivreDto;
import mg.bibliothek.librairie.service.LivreService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/livres")
@RequiredArgsConstructor
@Tag(name = "Livres", description = "Gestion des livres de la bibliotheque")
public class LivreController {

    private final LivreService livreService;

    @GetMapping
    @Operation(summary = "Lister tous les livres")
    public ResponseEntity<List<LivreDto>> findAll() {
        return ResponseEntity.ok(livreService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Trouver un livre par ID")
    public ResponseEntity<LivreDto> findById(@PathVariable Long id) {
        return ResponseEntity.ok(livreService.findById(id));
    }

    @GetMapping("/disponibles")
    @Operation(summary = "Lister les livres disponibles")
    public ResponseEntity<List<LivreDto>> findDisponibles() {
        return ResponseEntity.ok(livreService.findDisponibles());
    }

    @GetMapping("/recherche/titre")
    public ResponseEntity<List<LivreDto>> rechercherParTitre(@RequestParam String titre) {
        return ResponseEntity.ok(livreService.rechercherParTitre(titre));
    }

    @GetMapping("/recherche/auteur")
    public ResponseEntity<List<LivreDto>> rechercherParAuteur(@RequestParam String auteur) {
        return ResponseEntity.ok(livreService.rechercherParAuteur(auteur));
    }

    @PostMapping
    @Operation(summary = "Ajouter un nouveau livre")
    public ResponseEntity<LivreDto> creer(@Valid @RequestBody LivreDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(livreService.creer(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un livre")
    public ResponseEntity<LivreDto> modifier(@PathVariable Long id, @Valid @RequestBody LivreDto dto) {
        return ResponseEntity.ok(livreService.modifier(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un livre")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        livreService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
