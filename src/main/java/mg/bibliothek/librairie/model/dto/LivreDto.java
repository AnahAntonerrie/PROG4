package mg.bibliothek.librairie.model.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class LivreDto {
    private Long id;

    @NotBlank
    private String titre;

    @NotBlank
    private String auteur;

    @NotBlank
    private String isbn;

    private String genre;
    private LocalDate datePublication;
    private boolean disponible;
    private Integer nombreExemplaires;
}
