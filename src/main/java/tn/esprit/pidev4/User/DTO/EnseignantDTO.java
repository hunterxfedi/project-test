package tn.esprit.pidev4.User.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data // ✅ Inclut déjà @Getter, @Setter, @ToString, @EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor // ✅ Permet d'utiliser un constructeur vide
public class EnseignantDTO extends UserDTO{
    private String departement;

    public List<String> getDepartement() {
        List<String> list = new ArrayList<String>();
        list.add(departement);
        return list;
    }

    public void setDepartement(String departement) {
        this.departement = departement;
    }
}
