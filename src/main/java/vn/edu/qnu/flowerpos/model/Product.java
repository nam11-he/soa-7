package vn.edu.qnu.flowerpos.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String occasion; // Sinh nhat, Tot nghiep, Chuc mung, Khai truong, Ky niem, Valentine, Tri an, Moi dip
    private String wrappingStyle;
    private int preparationTimeMinutes;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private int stockQuantity;

    @Column(nullable = false)
    private boolean active = true; // BR-02: false = ngung kinh doanh

    public Product() {}

    public Product(String name, String occasion, String wrappingStyle, int prepMinutes,
                   BigDecimal price, int stockQuantity, boolean active) {
        this.name = name;
        this.occasion = occasion;
        this.wrappingStyle = wrappingStyle;
        this.preparationTimeMinutes = prepMinutes;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.active = active;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getOccasion() { return occasion; }
    public void setOccasion(String occasion) { this.occasion = occasion; }
    public String getWrappingStyle() { return wrappingStyle; }
    public void setWrappingStyle(String wrappingStyle) { this.wrappingStyle = wrappingStyle; }
    public int getPreparationTimeMinutes() { return preparationTimeMinutes; }
    public void setPreparationTimeMinutes(int preparationTimeMinutes) { this.preparationTimeMinutes = preparationTimeMinutes; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
