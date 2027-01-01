package vn.edu.qnu.flowerpos.pattern;

import java.math.BigDecimal;

/**
 * SINGLETON PATTERN (Double-Checked Locking, Thread-Safe)
 * Quan ly cau hinh dung chung duy nhat cho toan bo cua hang hoa FlowerPOS.
 */
public final class ShopConfigSingleton {

    private static volatile ShopConfigSingleton instance;

    private final String shopName;
    private final String hotline;
    private final int lowStockThreshold; // Nguong canh bao EX-03
    private final BigDecimal premiumWrapFee;
    private final BigDecimal luxuryWrapFee;

    private ShopConfigSingleton() {
        this.shopName = "Tiệm Hoa & Quà Tặng QNU";
        this.hotline = "0968 119 088";
        this.lowStockThreshold = 5;
        this.premiumWrapFee = new BigDecimal("30000");
        this.luxuryWrapFee = new BigDecimal("60000");
    }

    public static ShopConfigSingleton getInstance() {
        if (instance == null) {
            synchronized (ShopConfigSingleton.class) {
                if (instance == null) {
                    instance = new ShopConfigSingleton();
                }
            }
        }
        return instance;
    }

    public String getShopName() { return shopName; }
    public String getHotline() { return hotline; }
    public int getLowStockThreshold() { return lowStockThreshold; }
    public BigDecimal getPremiumWrapFee() { return premiumWrapFee; }
    public BigDecimal getLuxuryWrapFee() { return luxuryWrapFee; }

    public BigDecimal calculateWrapFee(String wrapStyle) {
        if ("Cao cấp".equalsIgnoreCase(wrapStyle)) {
            return premiumWrapFee;
        }
        if ("Sang trọng".equalsIgnoreCase(wrapStyle)) {
            return luxuryWrapFee;
        }
        return BigDecimal.ZERO;
    }
}
