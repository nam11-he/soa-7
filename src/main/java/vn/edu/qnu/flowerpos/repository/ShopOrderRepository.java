package vn.edu.qnu.flowerpos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.qnu.flowerpos.model.ShopOrder;
import java.util.List;

public interface ShopOrderRepository extends JpaRepository<ShopOrder, Long> {
    List<ShopOrder> findByCustomerUsernameOrderByCreatedAtDesc(String username);
    List<ShopOrder> findAllByOrderByCreatedAtDesc();
}
