package tn.esprit.pidev4.Offredestage.Repositories;

import tn.esprit.pidev4.Offredestage.Class.Candidature;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CandidatureRepository extends MongoRepository<Candidature, String> {
    List<Candidature> findByEmail(String email); // Find candidatures by user email
}
