package tn.esprit.pidev4.StageIng.Controllers;

import org.springframework.web.multipart.MultipartFile;

public class StageDocumentsDTO {
    private MultipartFile lettreAffectation;
    private MultipartFile journalStage;
    private MultipartFile rapportStage;

    // Getters and Setters
    public MultipartFile getLettreAffectation() {
        return lettreAffectation;
    }

    public void setLettreAffectation(MultipartFile lettreAffectation) {
        this.lettreAffectation = lettreAffectation;
    }

    public MultipartFile getJournalStage() {
        return journalStage;
    }

    public void setJournalStage(MultipartFile journalStage) {
        this.journalStage = journalStage;
    }

    public MultipartFile getRapportStage() {
        return rapportStage;
    }

    public void setRapportStage(MultipartFile rapportStage) {
        this.rapportStage = rapportStage;
    }
}

