package library.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users") 
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id") 
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(name = "full_name") 
    private String fullName;

    private String email;

    private String phone;

    // --- PHẦN SỬA ĐỔI ĐỂ PHÂN QUYỀN ---
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id") // Cột role_id trong bảng users
    private Role role; 
}