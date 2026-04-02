package library.demo.controller;

import library.demo.dto.BorrowDTO;
import library.demo.entity.Borrow;
import library.demo.service.BorrowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrows")
@CrossOrigin("*")
public class BorrowController {

    @Autowired
    private BorrowService borrowService;

    // Lấy danh sách tất cả phiếu mượn
    @GetMapping
    public List<BorrowDTO> getAllBorrows() {
        return borrowService.findAll();
    }
 
    // Xử lý tạo phiếu mượn mới
    @PostMapping
    public ResponseEntity<?> createBorrow(@RequestBody BorrowRequest request) {
        try {
            // Service phải trừ số lượng sách ở đây
            Borrow newBorrow = borrowService.saveBorrow(request.getUserId(), request.getBookId(), request.getDueDate());
            return ResponseEntity.ok(newBorrow);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Xử lý khi nhấn nút "Trả sách" - Trả về BorrowDTO sau khi cập nhật để JS nhận diện status mới
    @PutMapping("/{id}/return")
    public ResponseEntity<?> returnBook(@PathVariable Long id) {
        try {
            borrowService.returnBook(id); // Service phải check: nếu status đã là 'Đã trả' thì không +1 sách nữa
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

// Class Request để hứng dữ liệu từ Form
class BorrowRequest {
    private Long userId;
    private Long bookId;
    private String dueDate;
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
}