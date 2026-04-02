package library.demo.repository;

import library.demo.entity.Borrow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BorrowRepository extends JpaRepository<Borrow, Long> {
    
    // Tìm danh sách theo trạng thái (Ví dụ: Tìm các phiếu đang mượn "BORROWED")
    List<Borrow> findByStatus(String status);

    // Tìm kiếm các phiếu mượn của một User cụ thể
    List<Borrow> findByUserId(Long userId);
}