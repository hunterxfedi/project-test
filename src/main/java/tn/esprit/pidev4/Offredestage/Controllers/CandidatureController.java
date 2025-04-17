package tn.esprit.pidev4.Offredestage.Controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tn.esprit.pidev4.Offredestage.Class.Candidature;
import tn.esprit.pidev4.Offredestage.Class.StatutCandidature;
import tn.esprit.pidev4.Offredestage.Services.CandidatureService;

import java.util.List;

@RestController
@CrossOrigin("*")
@RequestMapping("/candidatures")
@RequiredArgsConstructor
public class CandidatureController {
    @Autowired
    private final CandidatureService candidatureService;

    // Soumettre une candidature (sans afficher le statut)
    @PostMapping("/submit")
    public ResponseEntity<?> soumettreCandidature(@RequestBody Candidature candidature) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName(); // Get logged-in user's email

            // 🔒 Check if the user is a STUDENT
            List<String> roles = auth.getAuthorities().stream()
                    .map(role -> role.getAuthority().replace("ROLE_", ""))
                    .toList();

            if (!roles.contains("STUDENT")) {
                return ResponseEntity.status(403).body("Seuls les étudiants peuvent soumettre une candidature.");
            }

            // Inject the logged-in user's email into the candidature
            candidature.setEmail(email);

            Candidature saved = candidatureService.soumettreCandidature(candidature);
            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur: " + e.getMessage());
        }
    }


    // Lire toutes les candidatures (exclut celles en EN_ATTENTE)
    @GetMapping("/all")
    public ResponseEntity<List<Candidature>> getAllCandidatures() {
        return ResponseEntity.ok(candidatureService.getAllCandidatures());
    }

    // Lire une candidature par ID
    @GetMapping("/{id}")
    public ResponseEntity<Candidature> getCandidatureById(@PathVariable String id) {
        return candidatureService.getCandidatureById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Mettre à jour le statut d'une candidature
    @PutMapping("/{id}/statut")
    public ResponseEntity<Void> updateStatut(@PathVariable String id, @RequestParam StatutCandidature statut) {
        candidatureService.updateStatutCandidature(id, statut);
        return ResponseEntity.noContent().build();
    }

    // Supprimer une candidature
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteCandidature(@PathVariable String id) {
        candidatureService.deleteCandidature(id);
        return ResponseEntity.noContent().build();
    }

    // Upload a motivation letter
    @PostMapping("/{id}/uploadLetter")
    public ResponseEntity<Void> uploadLetter(
            @PathVariable String id,
            @RequestParam("file") MultipartFile file
    ) {
        candidatureService.saveMotivationLetter(id, file);
        return ResponseEntity.ok().build();
    }

    // Download a motivation letter
    @GetMapping("/{id}/downloadLetter")
    public ResponseEntity<byte[]> downloadLetter(@PathVariable String id) {
        return candidatureService.getMotivationLetter(id);
    }

    @PostMapping("/{id}/uploadCv")
    public ResponseEntity<Void> uploadCv(
            @PathVariable String id,
            @RequestParam("file") MultipartFile file
    ) {
        candidatureService.saveCv(id, file);
        return ResponseEntity.ok().build();
    }

    // (Optional) Download a CV file
    @GetMapping("/{id}/downloadCv")
    public ResponseEntity<byte[]> downloadCv(@PathVariable String id) {
        return candidatureService.getCv(id);
    }


}
