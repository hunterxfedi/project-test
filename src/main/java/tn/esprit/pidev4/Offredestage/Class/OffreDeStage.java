package tn.esprit.pidev4.Offredestage.Class;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document(collection = "offres_stage") // Collection MongoDB
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OffreDeStage {
    @Id
    private String id;


    private String titre;

    private String description;

    private String domaine;


    private LocalDate dateDebut;


    private LocalDate dateFin;

    private int duree;

    private String typeStage;

    private Statut statut;


}


