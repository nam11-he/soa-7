package vn.edu.qnu.flowerpos.pattern;

import java.math.BigDecimal;

/**
 * PROTOTYPE PATTERN (Cloneable)
 * Cho phep nhan ban doc lap cau hinh goi qua, mau ruy bang, loi nhan thiep
 * cho tung dong gio hang va don hang ma khong bi ghi de tham chieu.
 */
public class GiftCustomization implements Cloneable {

    private String wrapStyle;    // Cơ bản | Cao cấp | Sang trọng
    private String ribbonColor;  // Đỏ | Vàng | Trắng | Hồng Pastel
    private String cardMessage;  // Lời nhắn ghi thiệp
    private BigDecimal extraFee;

    public GiftCustomization() {
        this("Cơ bản", "Đỏ", "", BigDecimal.ZERO);
    }

    public GiftCustomization(String wrapStyle, String ribbonColor, String cardMessage, BigDecimal extraFee) {
        this.wrapStyle = (wrapStyle == null || wrapStyle.isBlank()) ? "Cơ bản" : wrapStyle;
        this.ribbonColor = (ribbonColor == null || ribbonColor.isBlank()) ? "Đỏ" : ribbonColor;
        this.cardMessage = cardMessage == null ? "" : cardMessage;
        this.extraFee = extraFee == null ? ShopConfigSingleton.getInstance().calculateWrapFee(this.wrapStyle) : extraFee;
    }

    @Override
    public GiftCustomization clone() {
        try {
            return (GiftCustomization) super.clone();
        } catch (CloneNotSupportedException e) {
            return new GiftCustomization(this.wrapStyle, this.ribbonColor, this.cardMessage, this.extraFee);
        }
    }

    public GiftCustomization copy() {
        return this.clone();
    }

    public String getWrapStyle() { return wrapStyle; }
    public void setWrapStyle(String wrapStyle) {
        this.wrapStyle = wrapStyle;
        this.extraFee = ShopConfigSingleton.getInstance().calculateWrapFee(wrapStyle);
    }

    public String getRibbonColor() { return ribbonColor; }
    public void setRibbonColor(String ribbonColor) { this.ribbonColor = ribbonColor; }

    public String getCardMessage() { return cardMessage; }
    public void setCardMessage(String cardMessage) { this.cardMessage = cardMessage; }

    public BigDecimal getExtraFee() { return extraFee; }
    public void setExtraFee(BigDecimal extraFee) { this.extraFee = extraFee; }
}
