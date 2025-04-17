package tn.esprit.pidev4.Offredestage.Services;

import tn.esprit.pidev4.Offredestage.Class.OffreDeStage;
import tn.esprit.pidev4.Offredestage.Class.Statut;
import tn.esprit.pidev4.Offredestage.Repositories.OffreDeStageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OffreDeStageService {
    private final OffreDeStageRepository offreDeStageRepository;

    // Créer ou mettre à jour une offre de stage
    public OffreDeStage saveOffre(OffreDeStage offreDeStage) {
        if (offreDeStage.getStatut() == null) {
            offreDeStage.setStatut(Statut.ACTIVE); // Définir le statut par défaut sur ACTIVE
        }
        return offreDeStageRepository.save(offreDeStage);
    }

    // Mettre à jour le statut de l'offre
    public void updateStatut(String id, Statut statut) {
        Optional<OffreDeStage> offreOptional = offreDeStageRepository.findById(id);
        if (offreOptional.isPresent()) {
            OffreDeStage offre = offreOptional.get();
            offre.setStatut(statut); // Mettre à jour le statut
            offreDeStageRepository.save(offre);
        }
    }

    // Supprimer une offre de stage
    public void deleteOffre(String id) {
        offreDeStageRepository.deleteById(id);
    }

    // Lire toutes les offres
    public List<OffreDeStage> getAllOffres() {
        return offreDeStageRepository.findAll();
    }

    // Lire une offre par son ID
    public Optional<OffreDeStage> getOffreById(String id) {
        return offreDeStageRepository.findById(id);
    }
}
