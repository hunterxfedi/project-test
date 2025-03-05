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
import tn.esprit.pidev4.DTO.*;
import tn.esprit.pidev4.Repositories.UserRepository;

import java.util.HashMap;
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
    }

    @Value("${keycloak.auth-server-url}")
    private String keycloakServerUrl;

    @Value("${keycloak.realm}")
    private String keycloakRealm;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret}")
    private String clientSecret;

    public LoginResponse loginUser(LoginRequest loginRequest) {
        try {
            Keycloak keycloakInstance = KeycloakBuilder.builder()
                    .serverUrl(keycloakServerUrl)
                    .realm(keycloakRealm)
                    .clientId(clientId)
                    .clientSecret(clientSecret)
                    .grantType("password")
                    .username(loginRequest.getEmail())
                    .password(loginRequest.getPassword())
                    .build();

            AccessTokenResponse tokenResponse = keycloakInstance.tokenManager().getAccessToken();
            return new LoginResponse(tokenResponse.getToken(), tokenResponse.getRefreshToken());
        } catch (Exception e) {
            throw new RuntimeException("Invalid credentials!", e);
        }
    }

    public List<UserDTO> getAllUsers() {
        return keycloak.realm(keycloakRealm).users().list().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public UserDTO getUserById(String userId) {
        UserRepresentation user = keycloak.realm(keycloakRealm).users().get(userId).toRepresentation();
        return convertToDTO(user);
    }

    public void createUser(UserDTO userDTO) {
        try {
            UserRepresentation user = new UserRepresentation();
            user.setFirstName(userDTO.getFirstName());
            user.setLastName(userDTO.getLastName());
            user.setEmail(userDTO.getEmail());
            user.setEnabled(true);
            user.setUsername(userDTO.getEmail());
            user.setEmailVerified(true);

            // Initialize attributes if not already
            if (user.getAttributes() == null) {
                user.setAttributes(new HashMap<>());
            }

            // Assign role based on user type
            String role = determineUserRole(userDTO);
            user.setRealmRoles(List.of(role));

            // Add custom attributes based on user type
            if (userDTO instanceof AgentAdministratifDTO) {
                user.getAttributes().put("service", ((AgentAdministratifDTO) userDTO).getService());
            } else if (userDTO instanceof EnseignantDTO) {
                user.getAttributes().put("departement", ((EnseignantDTO) userDTO).getDepartement());
            } else if (userDTO instanceof EtudiantDTO) {
                user.getAttributes().put("specialite", ((EtudiantDTO) userDTO).getSpecialite());
                user.getAttributes().put("niveau", ((EtudiantDTO) userDTO).getNiveau());
            }

            // Generate password
            String passwordValue = generateRandomPassword();
            CredentialRepresentation password = new CredentialRepresentation();
            password.setType(CredentialRepresentation.PASSWORD);
            password.setValue(passwordValue);
            password.setTemporary(true);
            user.setCredentials(List.of(password));

            // Create the user in Keycloak
            Response response = keycloak.realm(keycloakRealm).users().create(user);
            if (response.getStatus() != 201) {
                throw new RuntimeException("Failed to create user: " + response.getStatus());
            }

            // Get the user ID and send verification email
            String userId = keycloak.realm(keycloakRealm).users()
                    .search(userDTO.getEmail()).stream()
                    .filter(u -> u.getEmail().equals(userDTO.getEmail()))
                    .findFirst()
                    .map(UserRepresentation::getId)
                    .orElseThrow(() -> new RuntimeException("User creation failed, no ID found."));

            sendVerificationEmail(userId);
            sendPasswordByEmail(userDTO.getEmail(), passwordValue);

        } catch (Exception e) {
            throw new RuntimeException("Error creating user: " + e.getMessage(), e);
        }
    }



    private String determineUserRole(UserDTO userDTO) {
        if (userDTO instanceof AgentAdministratifDTO) {
            return "ADMINSYS"; // Role for Agent
        } else if (userDTO instanceof EnseignantDTO) {
            return "TEACHER"; // Role for Teacher
        } else if (userDTO instanceof EtudiantDTO) {
            return "STUDENT"; // Role for Student
        } else {
            throw new RuntimeException("Unknown user type");
        }
    }


    private void sendVerificationEmail(String userId) {
        keycloak.realm(keycloakRealm).users().get(userId).executeActionsEmail(List.of("VERIFY_EMAIL"));
    }

    private String generateRandomPassword() {
        return RandomStringUtils.randomAlphanumeric(10);
    }

    private void sendPasswordByEmail(String email, String password) {
        System.out.println("Email sent to " + email + " with password: " + password);
    }

    public void updateUser(String userId, UserDTO userDTO) {
        UserRepresentation user = keycloak.realm(keycloakRealm).users().get(userId).toRepresentation();
        user.setFirstName(userDTO.getFirstName());
        user.setLastName(userDTO.getLastName());
        user.setEmail(userDTO.getEmail());

        keycloak.realm(keycloakRealm).users().get(userId).update(user);
    }

    public void deleteUser(String userId) {
        keycloak.realm(keycloakRealm).users().get(userId).remove();
    }

    private UserDTO convertToDTO(UserRepresentation user) {
        UserDTO dto = new UserDTO();
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        return dto;
    }

    public void forgotPassword(String email) {
        List<UserRepresentation> users = keycloak.realm(keycloakRealm).users().search(email);
        if (users.isEmpty()) {
            throw new RuntimeException("User not found with email: " + email);
        }
        String userId = users.get(0).getId();
        keycloak.realm(keycloakRealm).users().get(userId).executeActionsEmail(List.of("UPDATE_PASSWORD"));
        System.out.println("Password reset email sent to: " + email);
    }

    public String getSSOLoginUrl() {
        return keycloakServerUrl + "/realms/" + keycloakRealm + "/protocol/openid-connect/auth"
                + "?client_id=" + clientId
                + "&redirect_uri=http://localhost:4200/sso/callback"
                + "&response_type=code"
                + "&scope=openid";
    }
}
