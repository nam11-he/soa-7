package vn.edu.qnu.flowerpos.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import vn.edu.qnu.flowerpos.model.*;
import vn.edu.qnu.flowerpos.pattern.ShopConfigSingleton;
import vn.edu.qnu.flowerpos.repository.*;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserAccountRepository userRepo;
    private final ProductRepository productRepo;
    private final ShopOrderRepository orderRepo;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserAccountRepository userRepo, ProductRepository productRepo,
                           ShopOrderRepository orderRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.productRepo = productRepo;
        this.orderRepo = orderRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepo.count() == 0) {
            String pw = passwordEncoder.encode("123");
            userRepo.saveAll(List.of(
                new UserAccount("admin", pw, "Trần Văn Nam (Quản lý)", Role.MANAGER),
                new UserAccount("manager2", pw, "Phạm Quang Tùng (Quản lý)", Role.MANAGER),
                new UserAccount("staff1", pw, "Nguyễn Thị Hoa (Nhân viên)", Role.STAFF),
                new UserAccount("staff2", pw, "Lê Minh Khoa (Nhân viên)", Role.STAFF),
                new UserAccount("staff3", pw, "Phạm Nguyên Minh Tấn (NV)", Role.STAFF),
                new UserAccount("staff4", pw, "Võ Thu Trang (Nhân viên)", Role.STAFF),
                new UserAccount("khach1", pw, "Nguyễn An", Role.CUSTOMER),
                new UserAccount("khach2", pw, "Trần Bình", Role.CUSTOMER),
                new UserAccount("khach3", pw, "Lê Chi", Role.CUSTOMER),
                new UserAccount("khach4", pw, "Phạm Dũng", Role.CUSTOMER),
                new UserAccount("khach5", pw, "Hoàng Em", Role.CUSTOMER),
                new UserAccount("khach6", pw, "Đỗ Giang", Role.CUSTOMER),
                new UserAccount("khach7", pw, "Bùi Hải", Role.CUSTOMER),
                new UserAccount("khach8", pw, "Vũ Khánh", Role.CUSTOMER)
            ));
        }

        if (productRepo.count() == 0) {
            List<Product> products = List.of(
                new Product("Bó Hồng Đỏ Ecuador", "Sinh nhat", "Cao cấp", 25, bd(450000), 12, true),
                new Product("Hộp Hoa Tulip Hồng", "Sinh nhat", "Sang trọng", 35, bd(680000), 4, true),
                new Product("Bó Baby Trắng Tinh Khôi", "Sinh nhat", "Cơ bản", 15, bd(290000), 20, true),
                new Product("Giỏ Hoa Cẩm Tú Cầu Xanh", "Sinh nhat", "Cao cấp", 30, bd(520000), 3, true),
                new Product("Bó Hướng Dương Rạng Rỡ", "Tot nghiep", "Cơ bản", 20, bd(320000), 18, true),
                new Product("Bó Hướng Dương Kèm Gấu", "Tot nghiep", "Cao cấp", 25, bd(420000), 5, true),
                new Product("Hoa Cúc Tana Tốt Nghiệp", "Tot nghiep", "Cơ bản", 15, bd(260000), 14, true),
                new Product("Kệ Hoa Khai Trương 2 Tầng", "Khai truong", "Sang trọng", 60, bd(1450000), 6, true),
                new Product("Lẵng Hoa Đồng Tiền Phát Tài", "Khai truong", "Cao cấp", 40, bd(850000), 3, true),
                new Product("Kệ Hoa Lan Hồ Điệp Vàng", "Khai truong", "Sang trọng", 55, bd(1850000), 8, true),
                new Product("Giỏ Hoa Chúc Mừng Thăng Chức", "Chuc mung", "Cao cấp", 30, bd(590000), 15, true),
                new Product("Bình Hoa Ly Vàng Sang Trọng", "Chuc mung", "Sang trọng", 35, bd(740000), 10, true),
                new Product("Bó Hoa Cẩm Chướng Pastel", "Chuc mung", "Cơ bản", 20, bd(310000), 22, true),
                new Product("Bó 99 Hồng Nhung Vĩnh Cửu", "Valentine", "Sang trọng", 50, bd(1650000), 2, true),
                new Product("Hộp Trái Tim Hồng Đỏ", "Valentine", "Cao cấp", 30, bd(790000), 9, true),
                new Product("Bó Hồng Kem Kèm Socola", "Valentine", "Cao cấp", 25, bd(650000), 11, true),
                new Product("Giỏ Lan Mokara Kỷ Niệm", "Ky niem", "Cao cấp", 35, bd(620000), 13, true),
                new Product("Bó Mẫu Đơn Hồng Cao Cấp", "Ky niem", "Sang trọng", 40, bd(980000), 4, true),
                new Product("Hộp Quà Hoa Sáp & Nến Thơm", "Tri an", "Cao cấp", 20, bd(380000), 16, true),
                new Product("Chậu Lan Hồ Điệp Mini", "Tri an", "Cơ bản", 15, bd(450000), 7, true),
                new Product("Thiệp Chúc Mừng Thủ Công", "Moi dip", "Cơ bản", 5, bd(35000), 50, true),
                new Product("Gấu Bông Teddy Mini", "Moi dip", "Cơ bản", 5, bd(120000), 25, true),
                new Product("Bó Hoa Mùa Xuân (Ngừng bán)", "Moi dip", "Cơ bản", 20, bd(250000), 0, false),
                new Product("Giỏ Hoa Tết Cũ (Ngừng bán)", "Tet", "Cao cấp", 30, bd(550000), 2, false)
            );
            productRepo.saveAll(products);
        }

        if (orderRepo.count() == 0) {
            List<Product> all = productRepo.findAll();
            if (all.size() >= 5) {
                ShopOrder o1 = new ShopOrder("khach1", "Nguyễn An", "ONLINE");
                o1.addItem(new OrderItem(all.get(0).getId(), all.get(0).getName(), 1, all.get(0).getPrice(),
                        "Cao cấp", "Đỏ", "Chúc mừng sinh nhật vui vẻ!",
                        ShopConfigSingleton.getInstance().calculateWrapFee("Cao cấp")));
                o1.setStatus(OrderStatus.COMPLETED);
                orderRepo.save(o1);

                ShopOrder o2 = new ShopOrder("staff1", "Khách vãng lai (POS)", "POS");
                o2.addItem(new OrderItem(all.get(4).getId(), all.get(4).getName(), 2, all.get(4).getPrice(),
                        "Cơ bản", "Vàng", "Chúc mừng tốt nghiệp!", BigDecimal.ZERO));
                o2.setStatus(OrderStatus.PAID);
                orderRepo.save(o2);

                ShopOrder o3 = new ShopOrder("khach2", "Trần Bình", "ONLINE");
                o3.addItem(new OrderItem(all.get(1).getId(), all.get(1).getName(), 1, all.get(1).getPrice(),
                        "Sang trọng", "Hồng Pastel", "Mãi yêu em",
                        ShopConfigSingleton.getInstance().calculateWrapFee("Sang trọng")));
                o3.setStatus(OrderStatus.OPEN);
                orderRepo.save(o3);
            }
        }
    }

    private BigDecimal bd(long val) {
        return BigDecimal.valueOf(val);
    }
}
