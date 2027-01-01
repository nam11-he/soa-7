package vn.edu.qnu.flowerpos;

import org.salespointframework.EnableSalespoint;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

@EnableSalespoint
@SpringBootApplication
public class FlowerPosApplication {

    private final Environment env;

    public FlowerPosApplication(Environment env) {
        this.env = env;
    }

    public static void main(String[] args) {
        SpringApplication.run(FlowerPosApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void printStartupBanner() {
        String port = env.getProperty("local.server.port", env.getProperty("server.port", "8080"));
        System.out.println();
        System.out.println("=================================================================");
        System.out.println("  FLOWERPOS - DE TAI 12: QUAN LY CUA HANG HOA VA QUA TANG");
        System.out.println("  Framework : Salespoint 11.0.0 | Spring Boot 4.0.0 | Java 25");
        System.out.println("  Nhom 3    : Tran Van Nam - Pham Quang Tung - Pham Nguyen Minh Tan");
        System.out.println("-----------------------------------------------------------------");
        System.out.println("  TRUY CAP WEB:");
        System.out.println("    -> Trang chu / Catalog : http://localhost:" + port + "/catalog");
        System.out.println("    -> Dang nhap           : http://localhost:" + port + "/login");
        System.out.println("    -> Gio hang / Checkout : http://localhost:" + port + "/cart");
        System.out.println("    -> Lich su don hang    : http://localhost:" + port + "/orders");
        System.out.println("    -> Ton kho (EX-03)     : http://localhost:" + port + "/inventory");
        System.out.println("    -> H2 Console          : http://localhost:" + port + "/h2-console");
        System.out.println("-----------------------------------------------------------------");
        System.out.println("  TAI KHOAN DEMO:");
        System.out.println("    -> Quan ly   : admin / 123, manager2 / 123  (Role: MANAGER)");
        System.out.println("    -> Nhan vien : staff1, staff2, staff3 / 123 (Role: STAFF)");
        System.out.println("-----------------------------------------------------------------");
        System.out.println("  DU LIEU MAU: 30 SP (7 SP sap het <= 5, 3 SP ngung ban) + 5 don hang");
        System.out.println("  TAI LIEU DOC: docs/GIAI_THICH_TOAN_BO_DU_AN.md");
        System.out.println("=================================================================");
        System.out.println();
    }
}
