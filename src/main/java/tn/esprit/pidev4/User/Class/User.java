package tn.esprit.pidev4.User.Class;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users") // Defines the collection name in MongoDB
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public abstract class User {

    @Id
    private String id; // MongoDB uses ObjectId, so we store it as a String

    private String firstName;
    private String lastName;
    private String email;
}



