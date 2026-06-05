package mg.bibliothek.librairie.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "emprunt")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Emprunt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livre_id", nullable = false)
    private Livre livre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "membre_id", nullable = false)
    private Membre membre;

    @Column(nullable = false)
    @Builder.Default
    private LocalDate dateEmprunt = LocalDate.now();

    @Column(nullable = false)
    private LocalDate dateRetourPrevue;

    @Column
    private LocalDate dateRetourEffective;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatutEmprunt statut = StatutEmprunt.EN_COURS;

    public enum StatutEmprunt {
        EN_COURS, RETOURNE, EN_RETARD
    }
}
