package tn.esprit.pidev4.Offredestage.Class;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Builder
@Document(collection = "candidatures") // Collection MongoDB
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Candidature {

    @Id
    private String id; // MongoDB ID (String)

    private String email;



    private StatutCandidature statut; // Enum for status

    private String lettreMotivationPath; // path or URL to the file

    private String cvPath;

    private String offreId;
    @CreatedDate
    @Builder.Default
    private Date dateSoumission = new Date();
}
