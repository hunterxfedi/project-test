package tn.esprit.pidev4.StageIng.Class;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


@Document(collection = "stages")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StageIng {
    @Id
    private String id;
    private byte[] lettreAffectation; // Stockage en binaire
    private byte[] journalStage;
    private byte[] rapportStage;

    private boolean valide = false; // Statut de validation par l'encadrant
    private Double note;// Note attribuée par l'encadrant
}
