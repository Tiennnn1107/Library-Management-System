package library.demo.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "books")
@Data 
@NoArgsConstructor
@AllArgsConstructor
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "book_id") // SỬA: Khớp với tên cột trong SQL Server của Tiến
    private Long id;

    @Column(nullable = false)
    private String title;

    private String author;

    @Column(unique = true)
    private String isbn;

    private int quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id") // Đã khớp với SQL (category_id)
    private Category category;
}