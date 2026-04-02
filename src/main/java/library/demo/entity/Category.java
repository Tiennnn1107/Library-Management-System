package library.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnore; // Thêm cái này để tránh lỗi lặp vô tận
import java.util.List;

@Entity
@Table(name = "categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Nếu trong DB cột tên là category_id thì sửa lại name = "category_id"
    @Column(name = "category_id") 
    private Long id;

    @Column(nullable = false)
    private String name;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL)
    @JsonIgnore // Ngăn không cho in danh sách Book khi lấy Category (tránh lỗi vòng lặp)
    private List<Book> books;
}