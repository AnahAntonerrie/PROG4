package mg.bibliothek.librairie.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "livre")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Livre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre ne peut pas etre vide")
    @Column(nullable = false)
    private String titre;

    @NotBlank(message = "L'auteur ne peut pas etre vide")
    @Column(nullable = false)
    private String auteur;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String isbn;

    @Column
    private String genre;

    @Column
    private LocalDate datePublication;

    @Column(nullable = false)
    @Builder.Default
    private boolean disponible = true;

    @Column
    @Builder.Default
    private Integer nombreExemplaires = 1;
}
