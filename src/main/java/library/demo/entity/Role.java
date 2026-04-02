package library.demo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "roles")
@Data
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id")
    private Long id;

    // SỬA TẠI ĐÂY: Nếu SQL của bạn cột đó tên là 'name' thì bỏ @Column(name="role_name") đi
    @Column(name = "name") 
    private String name; 
}