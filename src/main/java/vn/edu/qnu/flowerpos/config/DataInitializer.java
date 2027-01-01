package vn.edu.qnu.flowerpos.config;

import org.javamoney.moneta.Money;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.stereotype.Component;
import vn.edu.qnu.flowerpos.model.GiftCustomization;
import vn.edu.qnu.flowerpos.model.GiftOrder;
import vn.edu.qnu.flowerpos.model.GiftProduct;
import vn.edu.qnu.flowerpos.repository.GiftCatalog;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements org.salespointframework.core.DataInitializer {

    private final UserAccountManagement userAccountManagement;
    private final GiftCatalog giftCatalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final OrderManagement<GiftOrder> orderManagement;

    public DataInitializer(UserAccountManagement userAccountManagement,
                           GiftCatalog giftCatalog,
                           UniqueInventory<UniqueInventoryItem> inventory,
                           OrderManagement<GiftOrder> orderManagement) {
        this.userAccountManagement = userAccountManagement;
        this.giftCatalog = giftCatalog;
        this.inventory = inventory;
        this.orderManagement = orderManagement;
    }

    @Override
    public void initialize() {
        // 1. 5 Tai khoan demo (2 MANAGER, 3 STAFF)
        UserAccount admin = createAccountIfMissing("admin", "123", "MANAGER");
        createAccountIfMissing("manager2", "123", "MANAGER");
        UserAccount staff1 = createAccountIfMissing("staff1", "123", "STAFF");
        UserAccount staff2 = createAccountIfMissing("staff2", "123", "STAFF");
        createAccountIfMissing("staff3", "123", "STAFF");

        // 2. 30 san pham hoa & qua tang da dang
        if (giftCatalog.findAll().isEmpty()) {
            record Seed(String name, long priceVnd, String occasion, String wrapping, int prepMin, int stock, boolean active) {}

            List<Seed> seeds = List.of(
                // Hoa sinh nhat
                new Seed("Bo Hong Do 12 Bong", 350000, "Sinh nhat", "Giay kraft cao cap", 20, 15, true),
                new Seed("Bo Hong Pastel 20 Bong", 520000, "Sinh nhat", "Giay lua hong", 25, 10, true),
                new Seed("Bo Baby Trang Tinh Khoi", 220000, "Sinh nhat", "Giay den sang trong", 15, 9, true),
                new Seed("Bo Baby Xanh Duong", 240000, "Sinh nhat", "Giay trang sua", 15, 4, true),       // EX-03
                new Seed("Hop Hoa Hong Sáp Thom", 390000, "Sinh nhat", "Hop tim co nap kinh", 10, 14, true),
                new Seed("Gio Hoa Cam Tu Cau Xanh", 620000, "Sinh nhat", "Gio may dan no lua", 30, 3, true), // EX-03

                // Hoa tot nghiep & chuc mung
                new Seed("Bo Huong Duong Rang Ro", 280000, "Tot nghiep", "Giay lua vang", 15, 22, true),
                new Seed("Bo Huong Duong 5 Bong Kem Gau", 360000, "Tot nghiep", "Giay kraft nau", 20, 16, true),
                new Seed("Bo Hoa Dong Tien Nhieu Mau", 260000, "Chuc mung", "Giay bong mo", 15, 12, true),
                new Seed( "Ke Hoa Khai Truong 2 Tang", 1450000, "Khai truong", "Ke go + ruy bang do", 60, 2, true), // EX-03
                new Seed("Gio Hoa Lan Ho Diep 5 Canh", 950000, "Khai truong", "Chau su trang", 45, 3, true),         // EX-03
                new Seed("Chau Lan Ho Diep Mini De Ban", 450000, "Khai truong", "Chau gom nhat", 20, 8, true),

                // Hoa ky niem & tinh yeu
                new Seed("Bo Tulip Pastel Han Quoc", 480000, "Ky niem", "Giay bong mo", 25, 4, true),          // EX-03
                new Seed("Bo Tulip Do 10 Bong", 550000, "Valentine", "Giay den han quoc", 25, 6, true),
                new Seed("Bo Hong Ecuador 9 Bong", 890000, "Valentine", "Giay nhung do", 30, 5, true),         // EX-03
                new Seed("Hop Hoa Mix Rose & Eustoma", 590000, "Ky niem", "Hop vuong kem no", 25, 7, true),
                new Seed("Bo Hoa Oai Huong Kho (Lavender)", 310000, "Ky niem", "Giay bao co dien", 10, 11, true),

                // Qua tang kem hoa
                new Seed("Hop Qua Nen Thom & Hoa Kho", 320000, "Sinh nhat", "Hop cung no lua", 15, 12, true),
                new Seed("Set Qua Tra Hoa Cuc & Mat Ong", 420000, "Tri an", "Hop go moc", 20, 2, true),        // EX-03
                new Seed("Gau Bong Mini Kem No", 150000, "Valentine", "Tui kinh trong suot", 10, 18, true),
                new Seed("Gau Bong Tot Nghiep 30cm", 190000, "Tot nghiep", "Tui qua quai xach", 5, 25, true),
                new Seed("Socola Truffle Hop 16 Vien", 270000, "Valentine", "Hop nhung do", 5, 20, true),
                new Seed("Binh Hoa Thuy Tinh Bac Au", 210000, "Tri an", "Hop xop chong soc", 10, 15, true),
                new Seed("Tinh Dau Khuech Tan Huong Hoa Hong", 290000, "Tri an", "Hop giay kraft", 5, 9, true),

                // Phu kien & thiep
                new Seed("Thiep Chuc Mung Handmade", 35000, "Moi dip", "Phong bi kraft", 5, 50, true),
                new Seed("Thiep Ep Kim Cao Cap", 55000, "Ky niem", "Phong bi do do", 5, 40, true),
                new Seed("Den LED Trang Tri Bo Hoa", 25000, "Moi dip", "Tui zip mini", 2, 60, true),

                // San pham ngung kinh doanh (test BR-02)
                new Seed("Bo Hoa Tet Phat Tai (Ngung ban)", 500000, "Tet", "Gio may dan", 30, 0, false),
                new Seed("Set Qua Trung Thu Co Dien (Ngung ban)", 650000, "Trung thu", "Hop giay cung", 20, 0, false),
                new Seed("Bo Hoa Dao Dong 2025 (Ngung ban)", 430000, "Tet", "Giay do", 25, 0, false)
            );

            List<GiftProduct> savedProducts = new ArrayList<>();
            for (Seed seed : seeds) {
                GiftProduct p = new GiftProduct(
                    seed.name(),
                    Money.of(seed.priceVnd(), "VND"),
                    seed.occasion(),
                    seed.wrapping(),
                    seed.prepMin()
                );
                p.setActive(seed.active());
                GiftProduct saved = giftCatalog.save(p);
                inventory.save(new UniqueInventoryItem(saved, Quantity.of(seed.stock())));
                savedProducts.add(saved);
            }

            // 3. Tao san 5 don hang mau de trang /orders co du lieu ngay
            createSampleOrder(admin, savedProducts.get(0), 1, savedProducts.get(24), 1,
                "Sinh nhat", "Cao cap", "Chuc mung sinh nhat tuoi moi that ruc ro!", new BigDecimal("25000"));
            createSampleOrder(staff1, savedProducts.get(6), 2, savedProducts.get(20), 1,
                "Tot nghiep", "Co ban", "Chuc mung ban tan cu nhan nhe!", BigDecimal.ZERO);
            createSampleOrder(staff2, savedProducts.get(10), 1, savedProducts.get(25), 1,
                "Khai truong", "Cao cap", "Khai truong hong phat, van su hanh thong!", new BigDecimal("25000"));
            createSampleOrder(staff1, savedProducts.get(17), 1, savedProducts.get(24), 2,
                "Sinh nhat", "Co ban", "Gui tang ban mot chut huong thom de chiu.", BigDecimal.ZERO);
            createSampleOrder(admin, savedProducts.get(13), 1, savedProducts.get(21), 1,
                "Valentine", "Cao cap", "Happy Valentine's Day!", new BigDecimal("25000"));
        }
    }

    private UserAccount createAccountIfMissing(String username, String password, String role) {
        return userAccountManagement.findByUsername(username)
            .orElseGet(() -> userAccountManagement.create(
                username,
                Password.UnencryptedPassword.of(password),
                Role.of(role)
            ));
    }

    private void createSampleOrder(UserAccount user,
                                   GiftProduct p1, int q1,
                                   GiftProduct p2, int q2,
                                   String occasion, String wrap, String msg, BigDecimal fee) {
        Cart cart = new Cart();
        cart.addOrUpdateItem(p1, Quantity.of(q1));
        cart.addOrUpdateItem(p2, Quantity.of(q2));

        GiftCustomization custom = new GiftCustomization(occasion, wrap, msg, fee);
        GiftOrder order = new GiftOrder(user.getId(), Cash.CASH, custom);
        cart.addItemsTo(order);
        orderManagement.payOrder(order);
        orderManagement.completeOrder(order);
        cart.clear();
    }
}
