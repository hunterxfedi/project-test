
package tn.esprit.pidev4.StageIng.Services;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import tn.esprit.pidev4.StageIng.Class.StageIng;
import tn.esprit.pidev4.StageIng.Repositories.StageIngRepository;

import java.io.IOException;
import java.util.List;

@Service
public class StageIngService {
    private final StageIngRepository stageIngRepository;

    public StageIngService(StageIngRepository stageIngRepository) {
        this.stageIngRepository = stageIngRepository;
    }

    // Submit internship documents
    public StageIng submitStage(MultipartFile lettreAffectation, MultipartFile journalStage, MultipartFile rapportStage) {
        try {
            byte[] lettreAffectationBytes = lettreAffectation.getBytes();
            byte[] journalStageBytes = journalStage.getBytes();
            byte[] rapportStageBytes = rapportStage.getBytes();

            StageIng stageIng = new StageIng();

            stageIng.setLettreAffectation(lettreAffectationBytes);
            stageIng.setJournalStage(journalStageBytes);
            stageIng.setRapportStage(rapportStageBytes);

            return stageIngRepository.save(stageIng);
        } catch (IOException e) {
            throw new RuntimeException("Failed to process uploaded files", e);
        }
    }
    public ResponseEntity<byte[]> getLettre(String id) {
        byte[] content = stageIngRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Stage not found"))
                .getLettreAffectation();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline().filename("lettre_affectation.pdf").build());

        return ResponseEntity.ok().headers(headers).body(content);
    }

    public ResponseEntity<byte[]> getJournal(String id) {
        byte[] content = stageIngRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Stage not found"))
                .getJournalStage();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline().filename("journal_stage.pdf").build());

        return ResponseEntity.ok().headers(headers).body(content);
    }

    public ResponseEntity<byte[]> getRapport(String id) {
        byte[] content = stageIngRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Stage not found"))
                .getRapportStage();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline().filename("rapport_stage.pdf").build());

        return ResponseEntity.ok().headers(headers).body(content);
    }



    // Retrieve all internships
    public List<StageIng> getAllStages() {
        return stageIngRepository.findAll();
    }

    // Update the grade (note) of the internship and set validation
    public StageIng updateStageGrade(String stageId, Double note) {
        return stageIngRepository.findById(stageId).map(stage -> {
            stage.setNote(note);

            // Check if the grade is greater than 10, then validate
            if (note > 10) {
                stage.setValide(true);
            }

            return stageIngRepository.save(stage);
        }).orElseThrow(() -> new RuntimeException("Stage not found"));
    }

    // Delete an internship entry
    public void deleteStage(String stageId) {
        stageIngRepository.deleteById(stageId);
    }
}
