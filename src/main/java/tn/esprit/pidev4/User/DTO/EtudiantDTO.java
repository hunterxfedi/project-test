package tn.esprit.pidev4.User.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data // ✅ Inclut déjà @Getter, @Setter, @ToString, @EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor // ✅ Permet d'utiliser un constructeur vide
public class EtudiantDTO extends UserDTO {
    private String specialite;
    private String niveau;

    public List<String> getSpecialite() {
        List<String> list = new ArrayList<String>();
        list.add(specialite);
        return list;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public List<String> getNiveau() {
        List<String> list = new ArrayList<String>();
        list.add(niveau);
        return list;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }
}
