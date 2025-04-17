package tn.esprit.pidev4.StageIng.Controllers;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tn.esprit.pidev4.StageIng.Class.StageIng;
import tn.esprit.pidev4.StageIng.Services.StageIngService;

import java.util.List;
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/stage-ing")
public class StageIngController {
    private final StageIngService stageIngService;

    public StageIngController(StageIngService stageIngService) {
        this.stageIngService = stageIngService;
    }

    @CrossOrigin(origins = "http://localhost:4200")// Submit internship documents (without setting note)
    @PostMapping(value = "/submit", consumes = "multipart/form-data")
    public ResponseEntity<?> submitStage(
            @RequestParam("lettreAffectation") MultipartFile lettreAffectation,
            @RequestParam("journalStage") MultipartFile journalStage,
            @RequestParam("rapportStage") MultipartFile rapportStage) {
        try {
            StageIng stageIng = stageIngService.submitStage(lettreAffectation, journalStage, rapportStage);
            return ResponseEntity.ok(stageIng);
        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body("File processing failed: " + e.getMessage());
        }
    }
    @GetMapping(value = "/{id}/downloadLettre", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadLettre(@PathVariable String id) {
        byte[] data = stageIngService.getLettre(id).getBody();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=Lettre_affectation.pdf")
                .body(data);
    }

    @GetMapping(value = "/{id}/downloadJournal", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadJournal(@PathVariable String id) {
        byte[] data = stageIngService.getJournal(id).getBody();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=journal_stage.pdf")
                .body(data);
    }

    @GetMapping(value = "/{id}/downloadRapport", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadRapport(@PathVariable String id) {
        byte[] data = stageIngService.getRapport(id).getBody();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=rapport_stage.pdf")
                .body(data);
    }



    // Get all internships
    @GetMapping("/all")
    public ResponseEntity<List<StageIng>> getAllStages() {
        return ResponseEntity.ok(stageIngService.getAllStages());
    }

    // Update the grade (note) of the internship and validate
    @PutMapping("/{id}/grade")
    public ResponseEntity<StageIng> updateStageGrade(@PathVariable String id, @RequestBody StageIng stageIng) {
        return ResponseEntity.ok(stageIngService.updateStageGrade(id, stageIng.getNote()));
    }




    // Delete an internship
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteStage(@PathVariable String id) {
        stageIngService.deleteStage(id);
        return ResponseEntity.noContent().build();
    }
}
