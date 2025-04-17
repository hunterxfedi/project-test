package tn.esprit.pidev4.AffectationStage.Services;

import org.springframework.stereotype.Service;
import tn.esprit.pidev4.AffectationStage.Class.Entreprise;
import tn.esprit.pidev4.AffectationStage.Repositories.EntrepriseRepository;

import java.util.List;
import java.util.Optional;

@Service
public class EntrepriseService {
    private final EntrepriseRepository entrepriseRepository;

    public EntrepriseService(EntrepriseRepository entrepriseRepository) {
        this.entrepriseRepository = entrepriseRepository;
    }

    // Ajouter une entreprise
    public Entreprise addEntreprise(Entreprise entreprise) {
        return entrepriseRepository.save(entreprise);
    }

    // Récupérer toutes les entreprises
    public List<Entreprise> getAllEntreprises() {
        return entrepriseRepository.findAll();
    }

    // Récupérer une entreprise par ID
    public Optional<Entreprise> getEntrepriseById(String id) {
        return entrepriseRepository.findById(id);
    }

    // Mettre à jour une entreprise
    public Entreprise updateEntreprise(String id, Entreprise entrepriseDetails) {
        return entrepriseRepository.findById(id).map(entreprise -> {
            entreprise.setNom(entrepriseDetails.getNom());
            entreprise.setAdresse(entrepriseDetails.getAdresse());
            entreprise.setTelephone(entrepriseDetails.getTelephone());
            entreprise.setRepresentant(entrepriseDetails.getRepresentant());
            return entrepriseRepository.save(entreprise);
        }).orElseThrow(() -> new RuntimeException("Entreprise non trouvée"));
    }

    // Supprimer une entreprise
    public void deleteEntreprise(String id) {
        entrepriseRepository.deleteById(id);
    }
}
