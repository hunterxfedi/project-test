package tn.esprit.pidev4.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.esprit.pidev4.DTO.*;
import tn.esprit.pidev4.Services.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/users")

public class UserController {
    @Autowired
    private final UserService userService;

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

    // ✅ Seuls les utilisateurs authentifiés peuvent accéder à cette route
    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    // ✅ Récupérer un utilisateur par ID
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable String id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    // ✅ Seul un ADMIN peut créer un utilisateur
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("agent")
    public ResponseEntity<String> createAgent(@RequestBody AgentAdministratifDTO userDTO) {
        userService.createUser(userDTO);
        return ResponseEntity.ok("Utilisateur créé avec succès ! Un email avec le mot de passe a été envoyé.");
    }

    // ✅ Seul un ADMIN peut créer un utilisateur
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("teacher")
    public ResponseEntity<String> createTeacher(@RequestBody EnseignantDTO userDTO) {
        userService.createUser(userDTO);
        return ResponseEntity.ok("Utilisateur créé avec succès ! Un email avec le mot de passe a été envoyé.");
    }

    // ✅ Seul un ADMIN peut créer un utilisateur
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("student")
    public ResponseEntity<String> createStudent(@RequestBody EtudiantDTO userDTO) {
        userService.createUser(userDTO);
        return ResponseEntity.ok("Utilisateur créé avec succès ! Un email avec le mot de passe a été envoyé.");
    }

    // ✅ Mise à jour d'un utilisateur
    @PutMapping("/{id}")
    public ResponseEntity<String> updateUser(@PathVariable String id, @RequestBody UserDTO userDTO) {
        userService.updateUser(id, userDTO);
        return ResponseEntity.ok("Utilisateur mis à jour avec succès !");
    }

    // ✅ Suppression d'un utilisateur
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable String id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("Utilisateur supprimé avec succès !");
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestParam String email) {
        try {
            userService.forgotPassword(email);
            return ResponseEntity.ok("Password reset email sent successfully.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/sso/login")
    public String getSSOLoginUrl() {
        return userService.getSSOLoginUrl();
    }

}
