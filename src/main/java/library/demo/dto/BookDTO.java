package library.demo.dto;

import lombok.Data;

@Data
public class BookDTO {
    private Long id;
    private String title;
    private String author;
    private String isbn;
    private Integer quantity;
    private Long categoryId;   // Dùng để nhận ID từ giao diện
    private String categoryName; // Dùng để hiển thị tên ra bảng
}