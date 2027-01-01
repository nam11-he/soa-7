package vn.edu.qnu.flowerpos.controller;

import org.salespointframework.order.Cart;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.qnu.flowerpos.config.ShopConfiguration;
import vn.edu.qnu.flowerpos.model.GiftCustomization;
import vn.edu.qnu.flowerpos.model.GiftProduct;
import vn.edu.qnu.flowerpos.repository.GiftCatalog;
import vn.edu.qnu.flowerpos.service.GiftSaleService;

import java.math.BigDecimal;

@Controller
@RequestMapping("/cart")
@SessionAttributes("cart")
@PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
public class CartController {

    private final GiftSaleService saleService;
    private final GiftCatalog giftCatalog;
    private final ShopConfiguration shopConfig;

    public CartController(GiftSaleService saleService,
                          GiftCatalog giftCatalog,
                          ShopConfiguration shopConfig) {
        this.saleService = saleService;
        this.giftCatalog = giftCatalog;
        this.shopConfig = shopConfig;
    }

    @ModelAttribute("cart")
    public Cart initializeCart() {
        return new Cart();
    }

    @GetMapping
    public String viewCart(@ModelAttribute Cart cart, Model model) {
        model.addAttribute("cart", cart);
        model.addAttribute("shopName", shopConfig.getShopName());
        model.addAttribute("premiumFee", shopConfig.getPremiumWrapFee());
        return "cart/view";
    }

    @PostMapping("/add")
    public String addToCart(@ModelAttribute Cart cart,
                            @RequestParam("productId") GiftProduct product,
                            @RequestParam(defaultValue = "1") int quantity,
                            RedirectAttributes redirectAttributes) {
        if (!product.isActive()) {
            redirectAttributes.addFlashAttribute("errorMessage", "San pham da ngung kinh doanh: " + product.getName());
            return "redirect:/catalog";
        }
        cart.addOrUpdateItem(product, Quantity.of(Math.max(1, quantity)));
        redirectAttributes.addFlashAttribute("successMessage", "Da them vao gio: " + product.getName());
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clearCart(@ModelAttribute Cart cart) {
        cart.clear();
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    public String checkout(@ModelAttribute Cart cart,
                           @LoggedIn UserAccount userAccount,
                           @RequestParam String occasion,
                           @RequestParam String wrappingStyle,
                           @RequestParam(defaultValue = "") String giftMessage,
                           RedirectAttributes redirectAttributes) {
        try {
            BigDecimal fee = "Cao cap".equalsIgnoreCase(wrappingStyle)
                    ? shopConfig.getPremiumWrapFee() : BigDecimal.ZERO;
            GiftCustomization template = new GiftCustomization(occasion, wrappingStyle, giftMessage, fee);
            saleService.checkout(cart, userAccount, template);
            redirectAttributes.addFlashAttribute("successMessage", "Thanh toan va luu don thanh cong!");
            return "redirect:/orders";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/cart";
        }
    }
}
