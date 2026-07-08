package controller;

import model.User;
import repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/users")
@CrossOrigin
public class AdminUserController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AdminUserController(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/add")
    public String addUser(@RequestBody User newUser) {
        if (userRepository.findByUsername(newUser.getUsername()).isPresent()) {
            return "Hata: Bu kullanıcı adı zaten alınmış!";
        }

        newUser.setPassword(passwordEncoder.encode(newUser.getPassword()));

        newUser.setRole(newUser.getRole().toUpperCase());
        userRepository.save(newUser);
        return "Kullanıcı başarıyla eklendi! Kullanıcı Adı: " + newUser.getUsername() + ", Rolü: " + newUser.getRole();
    }

    @DeleteMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        Optional<User> userOpt = userRepository.findById(id);

        if (userOpt.isPresent()) {
            String username = userOpt.get().getUsername();
            userRepository.deleteById(id);
            return "Kullanıcı başarıyla silindi! Silinen: " + username;
        }

        return "Hata: Kullanıcı bulunamadı!";
    }
}