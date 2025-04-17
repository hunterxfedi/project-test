package tn.esprit.pidev4.User.Repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.pidev4.User.Class.User;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByEmail(String email);
}
