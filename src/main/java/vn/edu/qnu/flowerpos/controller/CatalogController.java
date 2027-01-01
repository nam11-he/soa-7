package vn.edu.qnu.flowerpos.controller;

import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vn.edu.qnu.flowerpos.config.ShopConfiguration;
import vn.edu.qnu.flowerpos.model.GiftProduct;
import vn.edu.qnu.flowerpos.repository.GiftCatalog;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/catalog")
public class CatalogController {

    private final GiftCatalog giftCatalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final ShopConfiguration shopConfig;

    public CatalogController(GiftCatalog giftCatalog,
                             UniqueInventory<UniqueInventoryItem> inventory,
                             ShopConfiguration shopConfig) {
        this.giftCatalog = giftCatalog;
        this.inventory = inventory;
        this.shopConfig = shopConfig;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String occasion, Model model) {
        List<GiftProduct> products = (occasion != null && !occasion.isBlank())
                ? giftCatalog.findByOccasionContainingIgnoreCase(occasion)
                : giftCatalog.findAll().stream().toList();

        Map<String, Integer> stockMap = new HashMap<>();
        for (GiftProduct p : products) {
            int qty = inventory.findByProduct(p)
                    .map(item -> item.getQuantity().getAmount().intValue())
                    .orElse(0);
            stockMap.put(p.getId().toString(), qty);
        }

        model.addAttribute("products", products);
        model.addAttribute("stockMap", stockMap);
        model.addAttribute("threshold", shopConfig.getLowStockThreshold());
        model.addAttribute("shopName", shopConfig.getShopName());
        model.addAttribute("occasion", occasion == null ? "" : occasion);
        return "catalog";
    }
}
