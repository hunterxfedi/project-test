package tn.esprit.pidev4.User.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data // ✅ Inclut déjà @Getter, @Setter, @ToString, @EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor // ✅ Permet d'utiliser un constructeur vide
public class AgentAdministratifDTO extends UserDTO {
    private String service;

    public List<String> getService() {
        List<String> list = new ArrayList<String>();
        list.add(service);
        return list;
    }

    public void setService(String service) {
        this.service = service;
    }
}
