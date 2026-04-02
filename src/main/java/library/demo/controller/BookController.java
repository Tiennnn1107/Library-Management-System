package library.demo.controller;

import library.demo.dto.BookDTO;
import library.demo.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@CrossOrigin("*") 
public class BookController {

    @Autowired
    private BookService bookService;

    @GetMapping
    public List<BookDTO> getAll() {
        return bookService.getAllBooks();
    }

    // --- BỔ SUNG HÀM NÀY ĐỂ FIX LỖI 405 VÀ LỖI "KHÔNG TÌM THẤY THÔNG TIN" ---
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        try {
            BookDTO book = bookService.getBookById(id);
            return ResponseEntity.ok(book);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Không tìm thấy sách với ID: " + id);
        }
    }

    @PostMapping
    public ResponseEntity<BookDTO> add(@RequestBody BookDTO bookDTO) {
        return ResponseEntity.ok(bookService.createBook(bookDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody BookDTO bookDTO) {
        try {
            BookDTO updatedBook = bookService.updateBook(id, bookDTO);
            return ResponseEntity.ok(updatedBook);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Lỗi: Sách này đang có lịch sử mượn trả, không thể thay đổi thông tin quan trọng!");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Lỗi khi cập nhật sách: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            bookService.deleteBook(id);
            return ResponseEntity.ok("Xóa sách thành công!");
        } catch (DataIntegrityViolationException e) {
            // Fix lỗi khóa ngoại khi sách đang nằm trong bảng borrow_records
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Lỗi: Sách này đang được mượn hoặc đã có lịch sử mượn, KHÔNG THỂ XÓA!");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi hệ thống: " + e.getMessage());
        }
    }
}