package vn.edu.qnu.flowerpos.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private ShopOrder order;

    private Long productId;
    private String productName;
    private int quantity;
    private BigDecimal unitPrice;

    // Thuoc tinh tuy bien tu Prototype Pattern (GiftCustomization)
    private String wrapStyle;
    private String ribbonColor;
    private String cardMessage;
    private BigDecimal extraFee = BigDecimal.ZERO;

    public OrderItem() {}

    public OrderItem(Long productId, String productName, int quantity, BigDecimal unitPrice,
                     String wrapStyle, String ribbonColor, String cardMessage, BigDecimal extraFee) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.wrapStyle = wrapStyle;
        this.ribbonColor = ribbonColor;
        this.cardMessage = cardMessage;
        this.extraFee = extraFee == null ? BigDecimal.ZERO : extraFee;
    }

    public BigDecimal getLineTotal() {
        return unitPrice.add(extraFee).multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() { return id; }
    public ShopOrder getOrder() { return order; }
    public void setOrder(ShopOrder order) { this.order = order; }
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public String getWrapStyle() { return wrapStyle; }
    public String getRibbonColor() { return ribbonColor; }
    public String getCardMessage() { return cardMessage; }
    public BigDecimal getExtraFee() { return extraFee; }
}
