package tn.esprit.pidev4.AffectationStage.Repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.pidev4.AffectationStage.Class.Entreprise;

public interface EntrepriseRepository extends MongoRepository<Entreprise, String> {
}
