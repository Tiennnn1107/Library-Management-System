package library.demo.service;

import library.demo.dto.BookDTO;
import java.util.List;

public interface BookService {
    List<BookDTO> getAllBooks();
    BookDTO getBookById(Long id);
    BookDTO createBook(BookDTO bookDTO);
    void deleteBook(Long id);
    BookDTO updateBook(Long id, BookDTO bookDTO);
}