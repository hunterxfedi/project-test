package tn.esprit.pidev4.Class;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "enseignants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Enseignant extends User {
    private String departement;
}
