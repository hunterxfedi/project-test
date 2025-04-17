package tn.esprit.pidev4.AffectationStage.Class;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document(collection = "conventions") // Collection MongoDB
@Data // Génère automatiquement les getters, setters, toString, equals, hashCode
@NoArgsConstructor // Constructeur sans arguments
@AllArgsConstructor // Constructeur avec tous les arguments
public class Convention {
    @Id
    private String id;
    private String email;
    @DBRef
    private Entreprise entreprise;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate dateDebut;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate dateFin;

    private StatutConvention statut = StatutConvention.EN_ATTENTE;

    public Convention(String email, Entreprise entreprise, LocalDate dateDebut, LocalDate dateFin) {
        this.email = email;
        this.entreprise = entreprise;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.statut = StatutConvention.EN_ATTENTE;
    }
}
