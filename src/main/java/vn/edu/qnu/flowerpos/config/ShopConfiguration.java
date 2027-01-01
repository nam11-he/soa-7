package vn.edu.qnu.flowerpos.config;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;

/**
 * [SINGLETON] Spring Boot quan ly @Component mac dinh voi vong doi Singleton.
 */
@Component
public class ShopConfiguration {
    private final String shopName = "Tiem Hoa & Qua Tang QNU";
    private final int lowStockThreshold = 5; // Nguong canh bao EX-03
    private final BigDecimal premiumWrapFee = new BigDecimal("25000");

    public String getShopName() { return shopName; }
    public int getLowStockThreshold() { return lowStockThreshold; }
    public BigDecimal getPremiumWrapFee() { return premiumWrapFee; }
}
