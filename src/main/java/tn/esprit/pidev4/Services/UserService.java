package tn.esprit.pidev4.Services;

import jakarta.ws.rs.core.Response;
import org.apache.commons.lang3.RandomStringUtils;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.AccessTokenResponse;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tn.esprit.pidev4.DTO.LoginRequest;
import tn.esprit.pidev4.DTO.LoginResponse;
import tn.esprit.pidev4.DTO.UserDTO;
import tn.esprit.pidev4.Repositories.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service

public class UserService {

    @Autowired
    private final Keycloak keycloak;
    @Autowired
    private final UserRepository userRepository;

    public UserService(Keycloak keycloak, UserRepository userRepository) {
        this.keycloak = keycloak;
        this.userRepository = userRepository;
        System.out.println("Keycloak instance: " + keycloak);
        System.out.println("UserRepository instance: " + userRepository);
    }

    @Value("${keycloak.auth-server-url}")
    private String keycloakServerUrl;

    @Value("${keycloak.realm}")
    private String keycloakRealm;  // Fixed variable conflict

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret}")
    private String clientSecret;

    // ✅ Login User
    public LoginResponse loginUser(LoginRequest loginRequest) {
        try {
            Keycloak keycloakInstance = KeycloakBuilder.builder()
                    .serverUrl(keycloakServerUrl)
                    .realm(keycloakRealm)  // Use corrected variable
                    .clientId(clientId)
                    .clientSecret(clientSecret)
                    .grantType("password")
                    .username(loginRequest.getEmail())
                    .password(loginRequest.getPassword())
                    .build();
            try {
                AccessTokenResponse tokenResponse = keycloakInstance.tokenManager().getAccessToken();
                return new LoginResponse(tokenResponse.getToken(), tokenResponse.getRefreshToken());

            }catch (Exception e){
                e.printStackTrace();
                System.out.println(e.getMessage());
            }

        } catch (Exception e) {
            throw new RuntimeException("Invalid credentials!", e);
        }
        return null;
    }

    // ✅ Get All Users
    public List<UserDTO> getAllUsers() {
        System.out.println("teeeeeeeest");
        System.out.println(keycloak.realm(keycloakRealm).users().list());
        return keycloak.realm(keycloakRealm).users().list().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // ✅ Get User by ID
    public UserDTO getUserById(String userId) {
        UserRepresentation user = keycloak.realm(keycloakRealm).users().get(userId).toRepresentation();
        return convertToDTO(user);
    }

    // ✅ Create User with Secure Password
    public void createUser(UserDTO userDTO) {
        try {
            UserRepresentation user = new UserRepresentation();
            user.setFirstName(userDTO.getFirstName());
            user.setLastName(userDTO.getLastName());
            user.setEmail(userDTO.getEmail());
            user.setEnabled(true);
            user.setUsername(userDTO.getEmail());

            // ✅ Generate Secure Password
            String passwordValue = (userDTO.getPassword() != null && !userDTO.getPassword().isEmpty())
                    ? userDTO.getPassword()
                    : generateRandomPassword();

            CredentialRepresentation password = new CredentialRepresentation();
            password.setType(CredentialRepresentation.PASSWORD);
            password.setValue(passwordValue);
            password.setTemporary(true);
            user.setCredentials(List.of(password));

            Response response = keycloak.realm(keycloakRealm).users().create(user);
            if (response.getStatus() != 201) {
                throw new RuntimeException("Failed to create user: " + response.getStatus());
            }

            // ✅ Send Password by Email
            sendPasswordByEmail(userDTO.getEmail(), passwordValue);

        } catch (Exception e) {
            throw new RuntimeException("Error creating user: " + e.getMessage(), e);
        }
    }

    // ✅ Generate Secure Password
    private String generateRandomPassword() {
        return RandomStringUtils.randomAlphanumeric(10);
    }

    // ✅ Simulate Sending Password by Email
    private void sendPasswordByEmail(String email, String password) {
        System.out.println("Email sent to " + email + " with password: " + password);
    }

    // ✅ Update User
    public void updateUser(String userId, UserDTO userDTO) {
        UserRepresentation user = keycloak.realm(keycloakRealm).users().get(userId).toRepresentation();
        user.setFirstName(userDTO.getFirstName());
        user.setLastName(userDTO.getLastName());
        user.setEmail(userDTO.getEmail());

        keycloak.realm(keycloakRealm).users().get(userId).update(user);
    }

    // ✅ Delete User
    public void deleteUser(String userId) {
        keycloak.realm(keycloakRealm).users().get(userId).remove();
    }

    // ✅ Convert Keycloak User to DTO
    private UserDTO convertToDTO(UserRepresentation user) {
        UserDTO dto = new UserDTO();
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        return dto;
    }
}
