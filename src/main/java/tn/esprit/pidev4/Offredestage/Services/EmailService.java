package tn.esprit.pidev4.Offredestage.Services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import tn.esprit.pidev4.AffectationStage.Class.Convention;
import tn.esprit.pidev4.AffectationStage.Class.StatutConvention;
import tn.esprit.pidev4.Offredestage.Class.OffreDeStage;
import tn.esprit.pidev4.Offredestage.Class.StatutCandidature;

@Service
public class EmailService {

    @Autowired
    private final JavaMailSender mailSender;

    @Autowired
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendConventionStatusEmail(String to, StatutConvention statut, Convention convention) {
        String subject = "📢 Mise à jour du statut de votre convention de stage";
        String html = """
        <h2 style='color:#4CAF50;'>Mise à jour de votre convention</h2>
        <p>Bonjour,</p>
        <p>Le statut de votre convention de stage chez <strong>%s</strong> a été changé en :</p>
        <p style='font-size:18px; font-weight:bold; color:%s;'>%s</p>
        <p>🗓 Du <strong>%s</strong> au <strong>%s</strong></p>
        <p>Veuillez vous connecter à la plateforme pour consulter les détails.</p>
        <br>
        <p>Cordialement,<br><em>Service des stages ESPRIT</em></p>
        """.formatted(
                convention.getEntreprise().getNom(),
                statut == StatutConvention.VALIDÉE ? "#28a745" :
                        statut == StatutConvention.REFUSÉE ? "#dc3545" : "#ffc107",
                statut.name(),
                convention.getDateDebut(),
                convention.getDateFin()
        );

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            e.printStackTrace(); // or better: log the error
        }
    }


    @Async
    public void sendEmail(String to, String candidatureId, StatutCandidature statut, OffreDeStage offreDeStage) {
        // Generate HTML content dynamically based on candidature status and offer details
        String htmlContent = generateHtmlContent(candidatureId, statut, offreDeStage);

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message);

        try {
            helper.setTo(to);
            helper.setSubject("Candidature Status Update");
            helper.setText(htmlContent, true); // Set to true for HTML content
            mailSender.send(message);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }

    // Method to generate HTML content dynamically based on candidature status and offer details
    private String generateHtmlContent(String candidatureId, StatutCandidature statut, OffreDeStage offreDeStage) {
        StringBuilder htmlContentBuilder = new StringBuilder();

        htmlContentBuilder.append("<!DOCTYPE html>\n");
        htmlContentBuilder.append("<html lang=\"en\">\n");
        htmlContentBuilder.append("<head>\n");
        htmlContentBuilder.append("<meta charset=\"UTF-8\">\n");
        htmlContentBuilder.append("<title>Candidature Status Update</title>\n");
        htmlContentBuilder.append("<style>\n");
        htmlContentBuilder.append("body { font-family: Arial, sans-serif; color: #333; }\n");
        htmlContentBuilder.append("h1 { color: #4CAF50; }\n");
        htmlContentBuilder.append("p { font-size: 14px; }\n");
        htmlContentBuilder.append(".status { font-weight: bold; color: #e74c3c; }\n");
        htmlContentBuilder.append("</style>\n");
        htmlContentBuilder.append("</head>\n");
        htmlContentBuilder.append("<body>\n");

        htmlContentBuilder.append("<body style=\"font-family: Arial, sans-serif; color: #333; margin: 0; padding: 0;\">\n");
        htmlContentBuilder.append("<div style=\"background-image: url('https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQwkkgXA44hkLdlnMS4oLk1GcLoQ7ZXAYlrrw&s'); ");
        htmlContentBuilder.append("background-size: cover; background-repeat: no-repeat; background-position: center; ");
        htmlContentBuilder.append("padding: 40px;\">\n");

        htmlContentBuilder.append("<div style=\"background-color: rgba(255, 255, 255, 0.85); padding: 20px; border-radius: 8px;\">\n");

        htmlContentBuilder.append("<h1 style=\"color: #4CAF50;\">Candidature Status Update</h1>\n");
        htmlContentBuilder.append("<p>Dear Candidate N° <strong>").append(candidatureId).append("</strong>,</p>\n");
        htmlContentBuilder.append("<p>Your application for the position of <strong>").append(offreDeStage.getTitre()).append("</strong> has been <span style=\"font-weight:bold; color: #e74c3c;\">")
                .append(statut == StatutCandidature.ACCEPTEE ? "Accepted" : "Rejected")
                .append("</span>.</p>\n");
        htmlContentBuilder.append("<p>Best regards,<br>The Recruitment Team</p>\n");

        htmlContentBuilder.append("</div>\n"); // closing inner content box
        htmlContentBuilder.append("</div>\n"); // closing background
        htmlContentBuilder.append("</body>\n");


        return htmlContentBuilder.toString();
    }
}
