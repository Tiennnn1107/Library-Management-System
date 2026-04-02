package library.demo.controller;

import library.demo.entity.User;
import library.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/me")
    public Map<String, Object> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Map<String, Object> response = new HashMap<>();

        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            response.put("username", "Khách");
            return response;
        }

        String username = auth.getName();
        User user = userRepository.findByUsername(username).orElse(null);

        if (user != null) {
            response.put("id", user.getId());           // ← ĐÃ THÊM
            response.put("username", user.getUsername());
            response.put("fullName", user.getFullName());

            Map<String, String> roleMap = new HashMap<>();
            roleMap.put("name", user.getRole().getName());
            response.put("role", roleMap);
        }

        return response;
    }
}