package tn.esprit.pidev4.User.Services;

import jakarta.ws.rs.core.Response;
import org.apache.commons.lang3.RandomStringUtils;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.AccessTokenResponse;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tn.esprit.pidev4.User.DTO.*;
import tn.esprit.pidev4.User.Repositories.UserRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    public EtudiantDTO getEtudiantById(String id) {
        // Ici, récupère depuis la base MongoDB ou Keycloak si tu y stockes les attributs personnalisés

        UserRepresentation user = getUserById(id);
        if (user == null) return null;

        EtudiantDTO etudiantDTO = new EtudiantDTO();
        etudiantDTO.setId(user.getId());
        etudiantDTO.setFirstName(user.getFirstName());
        etudiantDTO.setLastName(user.getLastName());
        etudiantDTO.setEmail(user.getEmail());


        // Lire les attributs personnalisés (option et niveau)
        Map<String, List<String>> attributes = user.getAttributes();
        etudiantDTO.setSpecialite(attributes.getOrDefault("specialite", List.of("")).get(0));
        etudiantDTO.setNiveau(attributes.getOrDefault("niveau", List.of("")).get(0));

        return etudiantDTO;
    }


    public List<UserDTO> getAllUsers() {
        return keycloak.realm(keycloakRealm).users().list().stream()
                .map(user -> getUserById(user.getId())) // ✅ Fetch full user
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public UserRepresentation getUserById(String userId) {
        try {
            List<UserRepresentation> users = keycloak.realm("Pidev4").users().search("", 0, 100); // chercher tous si besoin

            for (UserRepresentation user : users) {
                if (user.getId().equals(userId)) {
                    return user; // ❗ Ici, ça retourne juste les infos sans rôle
                }
            }
        } catch (Exception e) {
            System.out.println("Erreur lors de la récupération de l'utilisateur: " + e.getMessage());
        }
        return null;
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

            if (user.getAttributes() == null) {
                user.setAttributes(new HashMap<>());
            }

            if (userDTO instanceof AgentAdministratifDTO) {
                user.getAttributes().put("service", ((AgentAdministratifDTO) userDTO).getService());
            } else if (userDTO instanceof EnseignantDTO) {
                user.getAttributes().put("departement", ((EnseignantDTO) userDTO).getDepartement());
            } else if (userDTO instanceof EtudiantDTO) {
                user.getAttributes().put("specialite", ((EtudiantDTO) userDTO).getSpecialite());
                user.getAttributes().put("niveau", ((EtudiantDTO) userDTO).getNiveau());
            }

            String passwordValue = generateRandomPassword();
            CredentialRepresentation password = new CredentialRepresentation();
            password.setType(CredentialRepresentation.PASSWORD);
            password.setValue(passwordValue);
            password.setTemporary(true);
            user.setCredentials(List.of(password));

            Response response = keycloak.realm(keycloakRealm).users().create(user);
            if (response.getStatus() != 201) {
                throw new RuntimeException("Failed to create user: " + response.getStatus());
            }

            String userId = keycloak.realm(keycloakRealm).users()
                    .search(userDTO.getEmail()).stream()
                    .filter(u -> u.getEmail().equals(userDTO.getEmail()))
                    .findFirst()
                    .map(UserRepresentation::getId)
                    .orElseThrow(() -> new RuntimeException("User creation failed, no ID found."));

            String roleName = determineUserRole(userDTO);
            RoleRepresentation roleRepresentation = keycloak.realm(keycloakRealm)
                    .clients()
                    .get(getClientUUID())
                    .roles()
                    .get(roleName)
                    .toRepresentation();

            keycloak.realm(keycloakRealm)
                    .users()
                    .get(userId)
                    .roles()
                    .clientLevel(getClientUUID())
                    .add(List.of(roleRepresentation));

            sendVerificationEmail(userId);
            sendPasswordByEmail(userDTO.getEmail(), passwordValue);

        } catch (Exception e) {
            throw new RuntimeException("Error creating user: " + e.getMessage(), e);
        }
    }

    private String determineUserRole(UserDTO userDTO) {
        if (userDTO instanceof AgentAdministratifDTO) {
            return "ADMINSYS";
        } else if (userDTO instanceof EnseignantDTO) {
            return "TEACHER";
        } else if (userDTO instanceof EtudiantDTO) {
            return "STUDENT";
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

    public UserDTO convertToDTO(UserRepresentation user) {
        UserDTO dto = new UserDTO();
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setId(user.getId());
        dto.setStatus(user.isEmailVerified());

        List<String> finalRoles = new ArrayList<>();
        List<String> allowedRoles = List.of("ADMINSYS", "TEACHER", "STUDENT");

        try {
            String clientUUID = getClientUUID();
            List<RoleRepresentation> clientRoles = keycloak.realm(keycloakRealm)
                    .users()
                    .get(user.getId())
                    .roles()
                    .clientLevel(clientUUID)
                    .listAll();

            for (RoleRepresentation role : clientRoles) {
                System.out.println("🔍 Role found: " + role.getName());
                if (allowedRoles.contains(role.getName().toUpperCase())) {
                    finalRoles.add(role.getName());
                }
            }

        } catch (Exception e) {
            System.out.println("❌ Error fetching client roles: " + e.getMessage());
        }

        if (finalRoles.isEmpty()) {
            finalRoles.add("UNKNOWN");
        }

        System.out.println("✅ User: " + user.getEmail() + " → Roles: " + finalRoles);
        dto.setRole(finalRoles);
        return dto;
    }

    private String getClientUUID() {
        String uuid = keycloak.realm(keycloakRealm)
                .clients()
                .findByClientId(clientId)
                .get(0)
                .getId();

        System.out.println("🔐 Using Client UUID: " + uuid);
        return uuid;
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
