package tn.esprit.pidev4.User.Class;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "etudiants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Etudiant extends User {
    private String specialite;
    private String niveau;

    @DBRef // References another MongoDB document (optional)
    private Enseignant enseignant; // Alternatively, store `private String enseignantId;`
}

