package tn.esprit.pidev4.DTO;

import lombok.*;

@Data // ✅ Inclut déjà @Getter, @Setter, @ToString, @EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor // ✅ Permet d'utiliser un constructeur vide
public class UserDTO {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String role; // Keycloak Role
    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
