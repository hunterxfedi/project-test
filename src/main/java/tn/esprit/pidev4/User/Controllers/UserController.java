package tn.esprit.pidev4.User.Controllers;

import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import tn.esprit.pidev4.User.DTO.*;
import tn.esprit.pidev4.User.Services.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * ✅ Login endpoint
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(userService.loginUser(loginRequest));
    }

    /**
     * ✅ Only authenticated users can access
     */
    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    /**
     * ✅ Get user info based on token
     */
    @GetMapping("/me")
    public ResponseEntity<?> getUserById() {
        var auth = SecurityContextHolder.getContext().getAuthentication();

        String userId = auth.getName(); // ou getSubject() si c’est un Jwt
        UserRepresentation user = userService.getUserById(userId);

        if (user == null) return ResponseEntity.notFound().build();

        // 🔥 Extraire les rôles depuis Authentication directement
        List<String> roles = auth.getAuthorities().stream()
                .map(grantedAuthority -> grantedAuthority.getAuthority().replace("ROLE_", ""))
                .toList();

        UserDTO userDTO = new UserDTO(user.getFirstName(), user.getLastName(), user.getEmail());
        userDTO.setId(user.getId());
        userDTO.setRole(roles); // ✅ now correct roles

        return ResponseEntity.ok(userDTO);
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('STUDENT')") // 🔐 Sécurité : accessible uniquement aux étudiants
    public ResponseEntity<EtudiantDTO> getStudentProfile() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        String userId = auth.getName();

        EtudiantDTO etudiant = userService.getEtudiantById(userId);
        if (etudiant == null) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(etudiant);
    }



    // ✅ Admin creates agent
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("agent")
    public ResponseEntity<String> createAgent(@RequestBody AgentAdministratifDTO userDTO) {
        userService.createUser(userDTO);
        return ResponseEntity.ok("Utilisateur créé avec succès ! Un email avec le mot de passe a été envoyé.");
    }

    // ✅ Admin creates teacher
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("teacher")
    public ResponseEntity<String> createTeacher(@RequestBody EnseignantDTO userDTO) {
        userService.createUser(userDTO);
        return ResponseEntity.ok("Utilisateur créé avec succès ! Un email avec le mot de passe a été envoyé.");
    }

    // ✅ Admin creates student
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("student")
    public ResponseEntity<String> createStudent(@RequestBody EtudiantDTO userDTO) {
        userService.createUser(userDTO);
        return ResponseEntity.ok("Utilisateur créé avec succès ! Un email avec le mot de passe a été envoyé.");
    }

    // ✅ Update user
    @PutMapping("/{id}")
    public ResponseEntity<String> updateUser(@PathVariable String id, @RequestBody UserDTO userDTO) {
        userService.updateUser(id, userDTO);
        return ResponseEntity.ok("Utilisateur mis à jour avec succès !");
    }

    // ✅ Delete user
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable String id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("Utilisateur supprimé avec succès !");
    }

    // ✅ Forgot password
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestParam String email) {
        try {
            userService.forgotPassword(email);
            return ResponseEntity.ok("Password reset email sent successfully.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ✅ SSO login URL
    @GetMapping("/sso/login")
    public String getSSOLoginUrl() {
        return userService.getSSOLoginUrl();
    }
}
