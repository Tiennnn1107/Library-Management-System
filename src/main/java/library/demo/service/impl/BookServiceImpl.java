package library.demo.service.impl;

import library.demo.dto.BookDTO;
import library.demo.entity.Book;
import library.demo.entity.Category;
import library.demo.repository.BookRepository;
import library.demo.repository.CategoryRepository;
import library.demo.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookServiceImpl implements BookService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public List<BookDTO> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public BookDTO getBookById(Long id) {
        // Tìm sách, nếu không thấy quăng lỗi rõ ràng để Controller bắt được
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sách ID: " + id));
        return convertToDTO(book);
    }

    @Override
    @Transactional
    public BookDTO createBook(BookDTO bookDTO) {
        Book book = new Book();
        // Sử dụng hàm copy chung để đảm bảo đồng nhất dữ liệu
        copyDtoToEntity(bookDTO, book);
        return convertToDTO(bookRepository.save(book));
    }

    @Override
    @Transactional
    public void deleteBook(Long id) {
        // Kiểm tra tồn tại trước khi xóa để tránh lỗi 500 không đáng có
        if (!bookRepository.existsById(id)) {
            throw new RuntimeException("Sách không tồn tại để xóa");
        }
        bookRepository.deleteById(id);
    }

    @Override
    @Transactional
    public BookDTO updateBook(Long id, BookDTO bookDTO) {
        // Tìm sách cần sửa
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sách không tồn tại với ID: " + id));

        // Cập nhật thông tin
        book.setTitle(bookDTO.getTitle());
        book.setAuthor(bookDTO.getAuthor());
        // Tránh lỗi null quantity nếu JS gửi thiếu
        book.setQuantity(bookDTO.getQuantity() != null ? bookDTO.getQuantity() : 0);
        book.setIsbn(bookDTO.getIsbn());

        // Xử lý Thể loại: Quan trọng để không bị lỗi 500 khi lưu
        if (bookDTO.getCategoryId() != null) {
            Category category = categoryRepository.findById(bookDTO.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Thể loại có ID " + bookDTO.getCategoryId() + " không tồn tại"));
            book.setCategory(category);
        } else {
            // Nếu gửi categoryId = null từ JS, có thể xóa thể loại hiện tại của sách (tùy nghiệp vụ)
            book.setCategory(null);
        }

        return convertToDTO(bookRepository.save(book));
    }

    // --- Helper Methods ---

    private BookDTO convertToDTO(Book book) {
        BookDTO dto = new BookDTO();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setIsbn(book.getIsbn());
        dto.setQuantity(book.getQuantity());
        
        // Đảm bảo trả về cả ID và Tên để Frontend hiển thị đúng
        if (book.getCategory() != null) {
            dto.setCategoryId(book.getCategory().getId());
            dto.setCategoryName(book.getCategory().getName());
        } else {
            dto.setCategoryName("Chưa phân loại");
        }
        return dto;
    }

    private void copyDtoToEntity(BookDTO dto, Book entity) {
        entity.setTitle(dto.getTitle());
        entity.setAuthor(dto.getAuthor());
        entity.setIsbn(dto.getIsbn());
        entity.setQuantity(dto.getQuantity() != null ? dto.getQuantity() : 0);
        
        if (dto.getCategoryId() != null) {
            categoryRepository.findById(dto.getCategoryId())
                    .ifPresent(entity::setCategory);
        }
    }
}