package controller;

import model.User;
import repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/admin")
public class AdminUserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Yeni kullanıcı ekleme ucu
    @PostMapping("/users")
    public ResponseEntity<?> createNewUser(@RequestBody User newUser) {
        try {
            if (newUser.getUsername() == null || newUser.getUsername().trim().isEmpty() ||
                    newUser.getPassword() == null || newUser.getPassword().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Kullanıcı adı ve şifre boş bırakılamaz!");
            }
            if (userRepository.findByUsername(newUser.getUsername().trim()).isPresent()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Bu kullanıcı adı zaten mevcut!");
            }
            if (newUser.getRole() == null || newUser.getRole().trim().isEmpty()) {
                newUser.setRole("EMPLOYEE");
            } else {
                newUser.setRole(newUser.getRole().trim().toUpperCase());
            }
            newUser.setPassword(passwordEncoder.encode(newUser.getPassword()));
            newUser.setUsername(newUser.getUsername().trim());
            userRepository.save(newUser);

            return ResponseEntity.ok("Kullanıcı başarıyla oluşturuldu.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Hata: " + e.getMessage());
        }
    }
    // AdminUserController.java sınıfı içine ekle:
    @GetMapping("/users/list")
    public ResponseEntity<?> listAllUsers() {
        try {
            // Sistemdeki tüm kullanıcıları listeler (şoförleri filtreye eklemek için)
            return ResponseEntity.ok(userRepository.findAll());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Kullanıcılar listelenemedi: " + e.getMessage());
        }
    }
}