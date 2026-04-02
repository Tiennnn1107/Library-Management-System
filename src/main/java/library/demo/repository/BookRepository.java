package library.demo.repository;

import library.demo.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    // Tìm kiếm sách theo tên (Custom query)
    List<Book> findByTitleContainingIgnoreCase(String title);
}