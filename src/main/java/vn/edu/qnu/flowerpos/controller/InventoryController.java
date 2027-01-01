package vn.edu.qnu.flowerpos.controller;

import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import vn.edu.qnu.flowerpos.config.ShopConfiguration;

import java.util.List;

@Controller
@RequestMapping("/inventory")
@PreAuthorize("hasRole('MANAGER')")
public class InventoryController {

    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final ShopConfiguration shopConfig;

    public InventoryController(UniqueInventory<UniqueInventoryItem> inventory,
                               ShopConfiguration shopConfig) {
        this.inventory = inventory;
        this.shopConfig = shopConfig;
    }

    @GetMapping
    public String viewInventory(Model model) {
        List<UniqueInventoryItem> items = inventory.findAll().stream().toList();
        int threshold = shopConfig.getLowStockThreshold();
        List<UniqueInventoryItem> lowStock = items.stream()
                .filter(i -> i.getQuantity().getAmount().intValue() <= threshold)
                .toList();

        model.addAttribute("items", items);
        model.addAttribute("lowStockCount", lowStock.size());
        model.addAttribute("threshold", threshold);
        model.addAttribute("shopName", shopConfig.getShopName());
        return "inventory";
    }
}
