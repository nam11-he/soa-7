package vn.edu.qnu.flowerpos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.qnu.flowerpos.model.Product;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByOccasionContainingIgnoreCase(String occasion);
    List<Product> findByActiveTrue();
}
