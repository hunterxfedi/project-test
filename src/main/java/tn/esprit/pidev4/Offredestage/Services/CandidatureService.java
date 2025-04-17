package tn.esprit.pidev4.Offredestage.Services;

import tn.esprit.pidev4.Offredestage.Class.Candidature;
import tn.esprit.pidev4.Offredestage.Class.OffreDeStage;
import tn.esprit.pidev4.Offredestage.Class.StatutCandidature;
import tn.esprit.pidev4.Offredestage.Repositories.CandidatureRepository;
import tn.esprit.pidev4.Offredestage.Repositories.OffreDeStageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CandidatureService {

    @Autowired
    private EmailService emailService;
    private final CandidatureRepository candidatureRepository;
    private final OffreDeStageRepository offreDeStageRepository;

    // Ajouter une candidature (statut forcé à EN_ATTENTE)
    public Candidature soumettreCandidature(Candidature candidature) {
        candidature.setStatut(StatutCandidature.EN_ATTENTE); // Toujours en attente au début
        candidature.setDateSoumission(new java.util.Date()); // Auto-fill date
        return candidatureRepository.save(candidature);
    }


    public List<Candidature> getAllCandidatures() {
        return candidatureRepository.findAll();
    }

    // Lire une candidature par ID
    public Optional<Candidature> getCandidatureById(String id) {
        return candidatureRepository.findById(id);
    }

    // Mettre à jour le statut d'une candidature
    public void updateStatutCandidature(String id, StatutCandidature statut) {
        candidatureRepository.findById(id).ifPresent(candidature -> {
            candidature.setStatut(statut);
            candidatureRepository.save(candidature);
            OffreDeStage offreDeStage = offreDeStageRepository.findById(candidature.getOffreId()).orElse(null);

            if (offreDeStage != null) {
                String to = candidature.getEmail();

                // Use the new HTML email method
                emailService.sendEmail(to, candidature.getId(), statut, offreDeStage);
            }
        });
    }

    // Supprimer une candidature
    public void deleteCandidature(String id) {
        candidatureRepository.deleteById(id);
    }


    private final String UPLOAD_DIR = "uploads/motivation-letters/";
    private final String CV_UPLOAD_DIR = "uploads/cv/";
    public void saveCv(String id, MultipartFile file) {
        // Find the candidature
        Candidature candidature = candidatureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidature not found"));

        try {
            // Build a unique file name for the CV
            String filename = "candidature-" + id + "-" + file.getOriginalFilename();
            Path filePath = Paths.get(CV_UPLOAD_DIR, filename);

            // Ensure the directory exists
            Files.createDirectories(filePath.getParent());

            // Save the file to the file system
            Files.write(filePath, file.getBytes());

            // Store the path in the candidature entity
            candidature.setCvPath(filePath.toString());

            candidatureRepository.save(candidature);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save CV file", e);
        }
    }

    public void saveMotivationLetter(String id, MultipartFile file) {
        // Find the candidature
        Candidature candidature = candidatureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidature not found"));

        try {
            // Build a unique file name, e.g. "candidature-<id>.pdf"
            String filename = "candidature-" + id + "-" + file.getOriginalFilename();
            Path filePath = Paths.get(UPLOAD_DIR, filename);

            // Ensure the directory exists
            Files.createDirectories(filePath.getParent());

            // Save the file to the file system
            Files.write(filePath, file.getBytes());

            // Store the path or filename in the candidature entity
            // so we can retrieve it later.
            candidature.setLettreMotivationPath(filePath.toString());

            candidatureRepository.save(candidature);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save file", e);
        }
    }

    public ResponseEntity<byte[]> getCv(String id) {
        Candidature candidature = candidatureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidature not found"));

        String filePath = candidature.getCvPath();
        if (filePath == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            byte[] fileContent = Files.readAllBytes(Paths.get(filePath));
            // Set the Content-Type header accordingly (e.g., application/pdf, or image/jpeg)
            return ResponseEntity.ok()
                    .header("Content-Type", "application/pdf")
                    .body(fileContent);
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }


    public ResponseEntity<byte[]> getMotivationLetter(String id) {
        Candidature candidature = candidatureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidature not found"));

        String filePath = candidature.getLettreMotivationPath();
        if (filePath == null) {
            // No letter uploaded
            return ResponseEntity.notFound().build();
        }

        try {
            byte[] fileContent = Files.readAllBytes(Paths.get(filePath));

            // Return as PDF (adjust if you store the mimeType, or if it's an image)
            // Or detect from extension, or store the MIME type in the DB.
            return ResponseEntity.ok()
                    .header("Content-Type", "application/pdf")
                    .body(fileContent);
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }


}
