package library.demo.service;

import library.demo.entity.Borrow;
import library.demo.entity.Book;
import library.demo.dto.BorrowDTO;
import library.demo.repository.BorrowRepository;
import library.demo.repository.BookRepository;
import library.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BorrowService {
    @Autowired
    private BorrowRepository borrowRepository;
    
    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private UserRepository userRepository;

    public List<BorrowDTO> findAll() {
        List<Borrow> borrows = borrowRepository.findAll();
        
        return borrows.stream().map(borrow -> {
            BorrowDTO dto = new BorrowDTO();
            dto.setId(borrow.getId());
            dto.setUserId(borrow.getUserId()); // ← THÊM DÒNG NÀY
            dto.setBorrowDate(borrow.getBorrowDate());
            dto.setDueDate(borrow.getDueDate());
            dto.setStatus(borrow.getStatus());
            
            bookRepository.findById(borrow.getBookId()).ifPresent(book -> {
                dto.setBookTitle(book.getTitle());
            });

            userRepository.findById(borrow.getUserId()).ifPresentOrElse(
                user -> dto.setUserName(user.getFullName()),
                () -> dto.setUserName("Không xác định (" + borrow.getUserId() + ")")
            );
            
            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional
    public Borrow saveBorrow(Long userId, Long bookId, String dueDateStr) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sách!"));

        if (book.getQuantity() > 0) {
            book.setQuantity(book.getQuantity() - 1);
            bookRepository.save(book);

            Borrow borrow = new Borrow();
            borrow.setUserId(userId);
            borrow.setBookId(bookId);
            borrow.setBorrowDate(LocalDate.now());
            borrow.setDueDate(LocalDate.parse(dueDateStr));
            borrow.setStatus("BORROWED");
            return borrowRepository.save(borrow);
        } else {
            throw new RuntimeException("Sách đã hết!");
        }
    }

    @Transactional
    public void returnBook(Long id) {
        Borrow borrow = borrowRepository.findById(id).orElseThrow();
        borrow.setReturnDate(LocalDate.now());
        borrow.setStatus("RETURNED");
        
        Book book = bookRepository.findById(borrow.getBookId()).orElse(null);
        if (book != null) {
            book.setQuantity(book.getQuantity() + 1);
            bookRepository.save(book);
        }
        borrowRepository.save(borrow);
    }
}