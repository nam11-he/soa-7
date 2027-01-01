package vn.edu.qnu.flowerpos.config;

import org.javamoney.moneta.Money;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.stereotype.Component;
import vn.edu.qnu.flowerpos.model.GiftProduct;
import vn.edu.qnu.flowerpos.repository.GiftCatalog;

import java.util.List;

@Component
public class DataInitializer implements org.salespointframework.core.DataInitializer {

    private final UserAccountManagement userAccountManagement;
    private final GiftCatalog giftCatalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;

    public DataInitializer(UserAccountManagement userAccountManagement,
                           GiftCatalog giftCatalog,
                           UniqueInventory<UniqueInventoryItem> inventory) {
        this.userAccountManagement = userAccountManagement;
        this.giftCatalog = giftCatalog;
        this.inventory = inventory;
    }

    @Override
    public void initialize() {
        // 1. Tai khoan demo (mat khau duoc Salespoint ma hoa tu dong)
        if (userAccountManagement.findByUsername("admin").isEmpty()) {
            userAccountManagement.create("admin", Password.UnencryptedPassword.of("123"), Role.of("MANAGER"));
        }
        if (userAccountManagement.findByUsername("staff1").isEmpty()) {
            userAccountManagement.create("staff1", Password.UnencryptedPassword.of("123"), Role.of("STAFF"));
        }
        if (userAccountManagement.findByUsername("staff2").isEmpty()) {
            userAccountManagement.create("staff2", Password.UnencryptedPassword.of("123"), Role.of("STAFF"));
        }

        // 2. Du lieu mau san pham hoa & qua tang (10 san pham)
        if (giftCatalog.findAll().isEmpty()) {
            record Seed(GiftProduct product, int stock) {}

            List<Seed> seeds = List.of(
                new Seed(new GiftProduct("Bo Hong Do 12 Bong", Money.of(350000, "VND"), "Sinh nhat", "Giay kraft cao cap", 20), 15),
                new Seed(new GiftProduct("Bo Huong Duong Rang Ro", Money.of(280000, "VND"), "Tot nghiep", "Giay lua vang", 15), 20),
                new Seed(new GiftProduct("Gio Hoa Lan Ho Diep", Money.of(950000, "VND"), "Khai truong", "Chau su trang", 45), 3),   // Sap het hang (EX-03)
                new Seed(new GiftProduct("Bo Tulip Pastel Han Quoc", Money.of(480000, "VND"), "Ky niem", "Giay bong mo", 25), 4),    // Sap het hang (EX-03)
                new Seed(new GiftProduct("Hop Qua Nen Thom & Hoa Kho", Money.of(320000, "VND"), "Sinh nhat", "Hop cung no lua", 15), 12),
                new Seed(new GiftProduct("Thiep Chuc Mung Handmade", Money.of(35000, "VND"), "Moi dip", "Phong bi kraft", 5), 50),
                new Seed(new GiftProduct("Gau Bong Mini Kem No", Money.of(150000, "VND"), "Valentine", "Tui kinh trong suot", 10), 18),
                new Seed(new GiftProduct("Set Qua Tra Hoa Cuc & Mat Ong", Money.of(420000, "VND"), "Tri an", "Hop go moc", 20), 2),   // Sap het hang (EX-03)
                new Seed(new GiftProduct("Bo Baby Trang Tinh Khoi", Money.of(220000, "VND"), "Sinh nhat", "Giay den sang trong", 15), 9),
                new Seed(new GiftProduct("Bo Hoa Tet Phat Tai (Ngung ban)", Money.of(500000, "VND"), "Tet", "Gio may dan", 30), 0)
            );

            // Danh dau san pham cuoi da ngung kinh doanh de test BR-02
            seeds.get(seeds.size() - 1).product().setActive(false);

            for (Seed seed : seeds) {
                GiftProduct saved = giftCatalog.save(seed.product());
                inventory.save(new UniqueInventoryItem(saved, Quantity.of(seed.stock())));
            }
        }
    }
}
