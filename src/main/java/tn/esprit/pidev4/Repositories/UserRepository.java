package tn.esprit.pidev4.Repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.pidev4.Class.User;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByEmail(String email);
}
