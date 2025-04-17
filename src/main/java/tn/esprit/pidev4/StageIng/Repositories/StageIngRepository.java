package tn.esprit.pidev4.StageIng.Repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.pidev4.StageIng.Class.StageIng;

import java.util.List;

public interface StageIngRepository extends MongoRepository<StageIng, String> {
    List<StageIng> findByValide(boolean valide); // Fetch validated/unvalidated internships
}
