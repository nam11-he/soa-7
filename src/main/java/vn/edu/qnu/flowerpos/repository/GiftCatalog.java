package vn.edu.qnu.flowerpos.repository;

import org.salespointframework.catalog.Catalog;
import vn.edu.qnu.flowerpos.model.GiftProduct;

import java.util.List;

public interface GiftCatalog extends Catalog<GiftProduct> {
    List<GiftProduct> findByActiveTrue();
    List<GiftProduct> findByOccasionContainingIgnoreCase(String occasion);
}
