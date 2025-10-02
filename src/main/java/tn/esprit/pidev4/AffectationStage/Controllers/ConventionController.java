package tn.esprit.pidev4.AffectationStage.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import tn.esprit.pidev4.AffectationStage.Class.Convention;
import tn.esprit.pidev4.AffectationStage.Class.StatutConvention;
import tn.esprit.pidev4.AffectationStage.Services.ConventionService;
import tn.esprit.pidev4.Offredestage.Services.EmailService;

import java.time.LocalDate;
import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/conventions")
public class ConventionController {
    private final ConventionService conventionService;



    public ConventionController(ConventionService conventionService) {
        this.conventionService = conventionService;
    }

    // Ajouter une convention (email pris automatiquement du token)
    // ✅ Mise à jour dans ConventionController






    @PostMapping("/add")
    public ResponseEntity<?> addConvention(@RequestParam String entrepriseId,
                                           @RequestParam String dateDebut,
                                           @RequestParam String dateFin) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();

            // ✅ Extract email from JWT claims
            String email = null;
            if (auth.getPrincipal() instanceof Jwt jwt) {
                // Try "email", fallback to "preferred_username"
                email = jwt.getClaimAsString("email");
                if (email == null || email.isBlank()) {
                    email = jwt.getClaimAsString("preferred_username");
                }
            }

            if (email == null || email.isBlank()) {
                return ResponseEntity.badRequest().body("Impossible de récupérer l'email de l'utilisateur.");
            }

            // ✅ Role check
            List<String> roles = auth.getAuthorities().stream()
                    .map(ga -> ga.getAuthority().replace("ROLE_", ""))
                    .toList();

            if (!roles.contains("STUDENT")) {
                return ResponseEntity.status(403).body("Seuls les étudiants peuvent créer une convention de stage.");
            }

            // ✅ Check for duplicate
            if (conventionService.conventionExistsByEmail(email)) {
                return ResponseEntity.badRequest().body("Une convention existe déjà pour cet utilisateur.");
            }

            LocalDate debut = LocalDate.parse(dateDebut);
            LocalDate fin = LocalDate.parse(dateFin);
            Convention convention = conventionService.addConvention(email, entrepriseId, debut, fin);
            return ResponseEntity.ok(convention);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur: " + e.getMessage());
        }
    }


    @GetMapping("/convention/exist")
    public ResponseEntity<Boolean> checkIfConventionExists(@RequestParam String email) {
        boolean exists = conventionService.conventionExistsByEmailAndStatut(email, StatutConvention.EN_ATTENTE);
        return ResponseEntity.ok(exists);
    }



    // Récupérer toutes les conventions
    @GetMapping("/getall")
    public ResponseEntity<List<Convention>> getAllConventions() {
        return ResponseEntity.ok(conventionService.getAllConventions());
    }

    @Autowired
    private EmailService emailService;

    // Mettre à jour le statut d'une convention
    @PutMapping("/{id}/status")
    public ResponseEntity<Convention> updateConventionStatus(@PathVariable String id,
                                                             @RequestParam String newStatus) {
        try {
            StatutConvention statut = StatutConvention.valueOf(newStatus.toUpperCase());
            Convention updatedConvention = conventionService.updateConventionStatus(id, statut);

            // ✅ Send email with full convention details
            emailService.sendConventionStatusEmail(
                    updatedConvention.getEmail(),
                    statut,
                    updatedConvention
            );

            return ResponseEntity.ok(updatedConvention);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }



    // Supprimer une convention
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteConvention(@PathVariable String id) {
        conventionService.deleteConvention(id);
        return ResponseEntity.noContent().build();
    }
}