package tn.esprit.pidev4.AffectationStage.Repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.pidev4.AffectationStage.Class.Convention;
import tn.esprit.pidev4.AffectationStage.Class.StatutConvention;

import java.util.List;

public interface ConventionRepository extends MongoRepository<Convention, String> {
    List<Convention> findByEmail(String email);
    boolean existsByEmailAndStatut(String email, StatutConvention statut);
// si tu veux optimiser
// Retrieve conventions for a specific student
}
