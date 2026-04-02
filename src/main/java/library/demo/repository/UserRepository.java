package library.demo.repository;

import library.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Tìm user theo username (Dùng cho đăng nhập)
    Optional<User> findByUsername(String username);
    
    // KIỂM TRA USERNAME TỒN TẠI (Thêm dòng này để hết lỗi ở AuthController)
    boolean existsByUsername(String username);
    
    // KIỂM TRA EMAIL TỒN TẠI
    boolean existsByEmail(String email);
}