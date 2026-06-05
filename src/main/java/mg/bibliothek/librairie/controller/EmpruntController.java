package mg.bibliothek.librairie.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import mg.bibliothek.librairie.model.dto.EmpruntDto;
import mg.bibliothek.librairie.model.dto.EmpruntRequest;
import mg.bibliothek.librairie.service.EmpruntService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/emprunts")
@RequiredArgsConstructor
@Tag(name = "Emprunts", description = "Gestion des ventena boky (emprunts de livres)")
public class EmpruntController {

    private final EmpruntService empruntService;

    @GetMapping
    public ResponseEntity<List<EmpruntDto>> findAll() {
        return ResponseEntity.ok(empruntService.findAll());
    }

    @PostMapping
    @Operation(summary = "Effectuer un emprunt (ventena boky)")
    public ResponseEntity<EmpruntDto> emprunter(@Valid @RequestBody EmpruntRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(empruntService.emprunter(request));
    }

    @PatchMapping("/{id}/retour")
    @Operation(summary = "Retourner un livre emprunte")
    public ResponseEntity<EmpruntDto> retourner(@PathVariable Long id) {
        return ResponseEntity.ok(empruntService.retourner(id));
    }

    @GetMapping("/membre/{membreId}")
    public ResponseEntity<List<EmpruntDto>> findByMembre(@PathVariable Long membreId) {
        return ResponseEntity.ok(empruntService.findByMembre(membreId));
    }

    @GetMapping("/en-retard")
    @Operation(summary = "Lister les emprunts en retard")
    public ResponseEntity<List<EmpruntDto>> findEnRetard() {
        return ResponseEntity.ok(empruntService.findEnRetard());
    }
}
