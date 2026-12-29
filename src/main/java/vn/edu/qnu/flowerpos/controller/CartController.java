package vn.edu.qnu.flowerpos.controller;

import org.salespointframework.order.Cart;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.qnu.flowerpos.config.ShopConfiguration;
import vn.edu.qnu.flowerpos.model.GiftCustomization;
import vn.edu.qnu.flowerpos.service.GiftSaleService;

import java.math.BigDecimal;

@Controller
@RequestMapping("/cart")
@SessionAttributes("cart")
@PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
public class CartController {

    private final GiftSaleService saleService;
    private final ShopConfiguration shopConfig;

    public CartController(GiftSaleService saleService, ShopConfiguration shopConfig) {
        this.saleService = saleService;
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
        return "cart/view";
    }

    @PostMapping("/checkout")
    public String checkout(@ModelAttribute Cart cart,
                           @LoggedIn UserAccount userAccount,
                           @RequestParam String occasion,
                           @RequestParam String wrappingStyle,
                           @RequestParam String giftMessage,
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
