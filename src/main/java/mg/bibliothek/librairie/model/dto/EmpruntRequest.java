package mg.bibliothek.librairie.model.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EmpruntRequest {

    @NotNull
    private Long livreId;

    @NotNull
    private Long membreId;

    @NotNull
    private LocalDate dateRetourPrevue;
}
