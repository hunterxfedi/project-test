package tn.esprit.pidev4.AffectationStage.Services;

import org.springframework.stereotype.Service;
import tn.esprit.pidev4.AffectationStage.Class.Convention;
import tn.esprit.pidev4.AffectationStage.Class.Entreprise;
import tn.esprit.pidev4.AffectationStage.Class.StatutConvention;
import tn.esprit.pidev4.AffectationStage.Repositories.ConventionRepository;
import tn.esprit.pidev4.AffectationStage.Repositories.EntrepriseRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class ConventionService {
    private final ConventionRepository conventionRepository;
    private final EntrepriseRepository entrepriseRepository;

    public ConventionService(ConventionRepository conventionRepository, EntrepriseRepository entrepriseRepository) {
        this.conventionRepository = conventionRepository;
        this.entrepriseRepository = entrepriseRepository;
    }
    public boolean conventionExistsByEmail(String email) {
        return conventionRepository.findAll().stream()
                .anyMatch(c -> c.getEmail().equalsIgnoreCase(email));
    }


    // Ajouter une nouvelle convention
    public Convention addConvention(String email, String entrepriseId, LocalDate dateDebut, LocalDate dateFin) {
        // Récupérer l'entreprise à partir de son ID
        Entreprise entreprise = entrepriseRepository.findById(entrepriseId)
                .orElseThrow(() -> new RuntimeException("Entreprise non trouvée"));

        // Créer la convention avec l'entreprise et l'email associé
        Convention convention = new Convention();
        convention.setEmail(email); // Utilisation de l'email passé en paramètre
        convention.setEntreprise(entreprise); // Lier l'entreprise
        convention.setDateDebut(dateDebut);
        convention.setDateFin(dateFin);
        convention.setStatut(StatutConvention.EN_ATTENTE); // Statut par défaut

        // Sauvegarder la convention dans la base de données
        return conventionRepository.save(convention);
    }


    // Récupérer toutes les conventions
    public List<Convention> getAllConventions() {
        return conventionRepository.findAll();
    }

    // Récupérer une convention par ID
    public Convention getConventionById(String id) {
        return conventionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Convention non trouvée"));
    }

    // Mettre à jour une convention
// Mettre à jour uniquement le statut d'une convention
    public Convention updateConventionStatus(String id, StatutConvention newStatus) {
        Convention convention = conventionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Convention non trouvée"));

        convention.setStatut(newStatus); // Mise à jour du statut uniquement
        return conventionRepository.save(convention);
    }
    public boolean conventionExistsByEmailAndStatut(String email, StatutConvention statut) {
        return conventionRepository.existsByEmailAndStatut(email, statut);
    }


    // Supprimer une convention
    public void deleteConvention(String id) {
        if (!conventionRepository.existsById(id)) {
            throw new RuntimeException("Convention non trouvée");
        }
        conventionRepository.deleteById(id);
    }




}