package vn.edu.qnu.flowerpos.model;

import jakarta.persistence.Entity;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;

@Entity
public class GiftProduct extends Product {

    private String occasion;
    private String wrappingStyle;
    private int preparationTimeMinutes;
    private boolean active = true;

    protected GiftProduct() {}

    public GiftProduct(String name, Money price, String occasion,
                       String wrappingStyle, int preparationTimeMinutes) {
        super(name, price);
        this.occasion = occasion;
        this.wrappingStyle = wrappingStyle;
        this.preparationTimeMinutes = preparationTimeMinutes;
        this.active = true;
    }

    public String getOccasion() { return occasion; }
    public void setOccasion(String occasion) { this.occasion = occasion; }
    public String getWrappingStyle() { return wrappingStyle; }
    public void setWrappingStyle(String wrappingStyle) { this.wrappingStyle = wrappingStyle; }
    public int getPreparationTimeMinutes() { return preparationTimeMinutes; }
    public void setPreparationTimeMinutes(int preparationTimeMinutes) { this.preparationTimeMinutes = preparationTimeMinutes; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
