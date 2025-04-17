package tn.esprit.pidev4.AffectationStage.Class;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "entreprises") // Collection MongoDB
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Entreprise {
    @Id
    private String id;
    private String nom;
    private String adresse;
    private String telephone;
    private String representant;
}
