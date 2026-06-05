package mg.bibliothek.librairie.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import mg.bibliothek.librairie.model.dto.MembreDto;
import mg.bibliothek.librairie.service.MembreService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/membres")
@RequiredArgsConstructor
@Tag(name = "Membres", description = "Gestion des membres de la bibliotheque")
public class MembreController {

    private final MembreService membreService;

    @GetMapping
    public ResponseEntity<List<MembreDto>> findAll() {
        return ResponseEntity.ok(membreService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MembreDto> findById(@PathVariable Long id) {
        return ResponseEntity.ok(membreService.findById(id));
    }

    @GetMapping("/actifs")
    public ResponseEntity<List<MembreDto>> findActifs() {
        return ResponseEntity.ok(membreService.findActifs());
    }

    @PostMapping
    @Operation(summary = "Inscrire un nouveau membre")
    public ResponseEntity<MembreDto> creer(@Valid @RequestBody MembreDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(membreService.creer(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MembreDto> modifier(@PathVariable Long id, @Valid @RequestBody MembreDto dto) {
        return ResponseEntity.ok(membreService.modifier(id, dto));
    }

    @PatchMapping("/{id}/desactiver")
    @Operation(summary = "Desactiver un membre")
    public ResponseEntity<Void> desactiver(@PathVariable Long id) {
        membreService.desactiver(id);
        return ResponseEntity.noContent().build();
    }
}
