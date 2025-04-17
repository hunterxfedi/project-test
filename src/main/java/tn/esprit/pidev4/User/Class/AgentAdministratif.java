package tn.esprit.pidev4.User.Class;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "agents_administratifs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AgentAdministratif extends User {
    private String service;
}
