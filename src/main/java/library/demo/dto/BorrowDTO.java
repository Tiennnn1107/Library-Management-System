package library.demo.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class BorrowDTO {
    private Long id;
    private Long userId;      // ← THÊM DÒNG NÀY
    private String userName;
    private String bookTitle;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private String status;
}