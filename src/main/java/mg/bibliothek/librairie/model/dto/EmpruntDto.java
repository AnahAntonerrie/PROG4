package mg.bibliothek.librairie.model.dto;

import lombok.*;
import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EmpruntDto {
    private Long id;
    private Long livreId;
    private String titreLivre;
    private Long membreId;
    private String nomMembre;
    private LocalDate dateEmprunt;
    private LocalDate dateRetourPrevue;
    private LocalDate dateRetourEffective;
    private String statut;
}
