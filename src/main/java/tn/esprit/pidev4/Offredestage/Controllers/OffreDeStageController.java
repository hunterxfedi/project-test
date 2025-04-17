
package tn.esprit.pidev4.Offredestage.Controllers;

import tn.esprit.pidev4.Offredestage.Class.OffreDeStage;
import tn.esprit.pidev4.Offredestage.Class.Statut;
import tn.esprit.pidev4.Offredestage.Services.OffreDeStageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/offres")
@RequiredArgsConstructor
@CrossOrigin("*") // Pour autoriser les requêtes du frontend
public class OffreDeStageController {
    private final OffreDeStageService offreDeStageService;

    // Create or Update OffreDeStage
    @PostMapping("/create")
    public ResponseEntity<OffreDeStage> createOrUpdateOffre(@RequestBody OffreDeStage offreDeStage) {
        // Si le statut est null, on le définit comme ACTIVE par défaut lors de l'ajout
        if (offreDeStage.getStatut() == null) {
            offreDeStage.setStatut(Statut.ACTIVE);
        }
        return ResponseEntity.ok(offreDeStageService.saveOffre(offreDeStage));
    }

    // Mettre à jour le statut de l'offre
    @PatchMapping("/{id}/statut")
    public ResponseEntity<Void> updateStatut(@PathVariable String id, @RequestParam Statut statut) {
        // Si le statut est COMPLETED, on supprime l'offre
        if (statut == Statut.COMPLETED) {
            offreDeStageService.deleteOffre(id); // Supprime l'offre
            return ResponseEntity.noContent().build();
        } else {
            // Sinon, on met à jour simplement le statut
            offreDeStageService.updateStatut(id, statut);
            return ResponseEntity.ok().build();
        }
    }

    // Récupérer toutes les offres
    @GetMapping("/getall")
    public ResponseEntity<List<OffreDeStage>> getAllOffres() {
        return ResponseEntity.ok(offreDeStageService.getAllOffres());
    }

    // Récupérer une offre par ID
    @GetMapping("get/{id}")
    public ResponseEntity<OffreDeStage> getOffreById(@PathVariable String id) {
        Optional<OffreDeStage> offre = offreDeStageService.getOffreById(id);
        return offre.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Supprimer une offre
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOffre(@PathVariable String id) {
        offreDeStageService.deleteOffre(id);
        return ResponseEntity.noContent().build();
    }
}
