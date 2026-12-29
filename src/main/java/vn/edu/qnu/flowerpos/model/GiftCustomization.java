package vn.edu.qnu.flowerpos.model;

import java.math.BigDecimal;

public class GiftCustomization implements GiftPrototype {
    private String occasion;
    private String wrappingStyle;
    private String giftMessage;
    private BigDecimal extraFee;

    public GiftCustomization(String occasion, String wrappingStyle,
                             String giftMessage, BigDecimal extraFee) {
        this.occasion = occasion;
        this.wrappingStyle = wrappingStyle;
        this.giftMessage = giftMessage;
        this.extraFee = extraFee;
    }

    @Override
    public GiftCustomization cloneGift() {
        return new GiftCustomization(this.occasion, this.wrappingStyle,
                                     this.giftMessage, this.extraFee);
    }

    public String getOccasion() { return occasion; }
    public void setOccasion(String occasion) { this.occasion = occasion; }
    public String getWrappingStyle() { return wrappingStyle; }
    public void setWrappingStyle(String wrappingStyle) { this.wrappingStyle = wrappingStyle; }
    public String getGiftMessage() { return giftMessage; }
    public void setGiftMessage(String giftMessage) { this.giftMessage = giftMessage; }
    public BigDecimal getExtraFee() { return extraFee; }
    public void setExtraFee(BigDecimal extraFee) { this.extraFee = extraFee; }
}
