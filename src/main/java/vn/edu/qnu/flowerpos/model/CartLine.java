package vn.edu.qnu.flowerpos.model;

import vn.edu.qnu.flowerpos.pattern.GiftCustomization;
import java.math.BigDecimal;
import java.util.UUID;

public class CartLine {
    private final String lineId = UUID.randomUUID().toString();
    private final Product product;
    private int quantity;
    private GiftCustomization customization;

    public CartLine(Product product, int quantity, GiftCustomization customization) {
        this.product = product;
        this.quantity = quantity;
        // Prototype Pattern: luon clone ban doc lap de khong dung chung tham chieu
        this.customization = customization.copy();
    }

    public BigDecimal getLineTotal() {
        return product.getPrice()
                .add(customization.getExtraFee())
                .multiply(BigDecimal.valueOf(quantity));
    }

    public String getLineId() { return lineId; }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public GiftCustomization getCustomization() { return customization; }
    public void setCustomization(GiftCustomization customization) {
        this.customization = customization.copy();
    }
}
