package vn.edu.qnu.flowerpos.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.qnu.flowerpos.model.*;
import vn.edu.qnu.flowerpos.pattern.GiftCustomization;
import vn.edu.qnu.flowerpos.pattern.ShopConfigSingleton;
import vn.edu.qnu.flowerpos.repository.ProductRepository;
import vn.edu.qnu.flowerpos.repository.ShopOrderRepository;
import vn.edu.qnu.flowerpos.repository.UserAccountRepository;
import vn.edu.qnu.flowerpos.service.GiftSaleService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
public class FlowerPosController {

    private final ProductRepository productRepo;
    private final ShopOrderRepository orderRepo;
    private final UserAccountRepository userRepo;
    private final GiftSaleService saleService;

    public FlowerPosController(ProductRepository productRepo, ShopOrderRepository orderRepo,
                               UserAccountRepository userRepo, GiftSaleService saleService) {
        this.productRepo = productRepo;
        this.orderRepo = orderRepo;
        this.userRepo = userRepo;
        this.saleService = saleService;
    }

    @ModelAttribute
    public void addGlobalAttributes(Model model) {
        ShopConfigSingleton cfg = ShopConfigSingleton.getInstance();
        model.addAttribute("shopName", cfg.getShopName());
        model.addAttribute("hotline", cfg.getHotline());
        model.addAttribute("threshold", cfg.getLowStockThreshold());
    }

    @SuppressWarnings("unchecked")
    private List<CartLine> getCart(HttpSession session) {
        List<CartLine> cart = (List<CartLine>) session.getAttribute("CART");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("CART", cart);
        }
        return cart;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/catalog";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/catalog")
    public String catalog(@RequestParam(required = false, defaultValue = "") String occasion, Model model) {
        List<Product> products = occasion.isBlank()
                ? productRepo.findAll()
                : productRepo.findByOccasionContainingIgnoreCase(occasion.trim());
        model.addAttribute("products", products);
        model.addAttribute("occasion", occasion);
        return "catalog";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            @RequestParam(defaultValue = "Cơ bản") String wrapStyle,
                            @RequestParam(defaultValue = "Đỏ") String ribbonColor,
                            @RequestParam(defaultValue = "") String cardMessage,
                            HttpSession session, RedirectAttributes ra) {
        try {
            Product product = productRepo.findById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm."));
            saleService.validateCanAdd(product, quantity);

            GiftCustomization proto = new GiftCustomization(
                    wrapStyle, ribbonColor, cardMessage,
                    ShopConfigSingleton.getInstance().calculateWrapFee(wrapStyle)
            );
            getCart(session).add(new CartLine(product, quantity, proto));
            ra.addFlashAttribute("successMessage", "Đã thêm \"" + product.getName() + "\" vào giỏ hàng.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/catalog";
    }

    @GetMapping("/cart")
    public String viewCart(Authentication auth, HttpSession session, Model model) {
        List<CartLine> cart = getCart(session);
        BigDecimal total = cart.stream().map(CartLine::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        UserAccount currentUser = auth != null ? userRepo.findByUsername(auth.getName()).orElse(null) : null;
        model.addAttribute("cartLines", cart);
        model.addAttribute("cartTotal", total);
        model.addAttribute("currentUser", currentUser);
        return "cart/view";
    }

    @PostMapping("/cart/customize")
    public String customizeLine(@RequestParam String lineId,
                                @RequestParam String wrapStyle,
                                @RequestParam String ribbonColor,
                                @RequestParam(defaultValue = "") String cardMessage,
                                HttpSession session, RedirectAttributes ra) {
        for (CartLine line : getCart(session)) {
            if (line.getLineId().equals(lineId)) {
                GiftCustomization updated = line.getCustomization().copy();
                updated.setWrapStyle(wrapStyle);
                updated.setRibbonColor(ribbonColor);
                updated.setCardMessage(cardMessage);
                line.setCustomization(updated);
                ra.addFlashAttribute("successMessage", "Đã cập nhật tùy biến quà tặng (Prototype cloned).");
                break;
            }
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String removeLine(@RequestParam String lineId, HttpSession session) {
        getCart(session).removeIf(l -> l.getLineId().equals(lineId));
        return "redirect:/cart";
    }

    @PostMapping("/cart/checkout")
    public String checkout(@RequestParam(defaultValue = "") String customerName,
                           @RequestParam(defaultValue = "") String customerPhone,
                           @RequestParam(defaultValue = "") String deliveryAddress,
                           @RequestParam(defaultValue = "") String deliveryNote,
                           Authentication auth, HttpSession session, RedirectAttributes ra) {
        try {
            boolean isStaff = auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_STAFF"));
            String channel = isStaff ? "POS" : "ONLINE";
            UserAccount user = userRepo.findByUsername(auth.getName()).orElse(null);

            String finalName = !customerName.isBlank() ? customerName.trim()
                    : (user != null && user.getFullName() != null ? user.getFullName() : auth.getName());
            String finalPhone = !customerPhone.isBlank() ? customerPhone.trim()
                    : (user != null && user.getPhone() != null ? user.getPhone() : "Chưa cung cấp");
            String finalAddress = !deliveryAddress.isBlank() ? deliveryAddress.trim()
                    : (user != null && user.getDefaultAddress() != null ? user.getDefaultAddress() : "Nhận tại quầy");

            ShopOrder order = saleService.checkout(
                    auth.getName(), finalName, finalPhone, finalAddress, deliveryNote.trim(),
                    channel, getCart(session)
            );
            getCart(session).clear();
            ra.addFlashAttribute("successMessage", "Đặt hàng thành công! Mã đơn #" + order.getId() + " (" + channel + ").");
            return "redirect:/orders";
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/cart";
        }
    }

    @GetMapping("/orders")
    public String orders(Authentication auth, Model model) {
        boolean isPrivileged = auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_MANAGER"))
                || auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_STAFF"));
        List<ShopOrder> orders = isPrivileged
                ? orderRepo.findAllByOrderByCreatedAtDesc()
                : orderRepo.findByCustomerUsernameOrderByCreatedAtDesc(auth.getName());
        model.addAttribute("orders", orders);
        return "orders";
    }

    @PostMapping("/orders/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam OrderStatus status,
                               Authentication auth, RedirectAttributes ra) {
        boolean isPrivileged = auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_MANAGER"))
                || auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_STAFF"));
        if (!isPrivileged) {
            ra.addFlashAttribute("errorMessage", "Bạn không có quyền cập nhật trạng thái đơn.");
            return "redirect:/orders";
        }
        orderRepo.findById(id).ifPresent(o -> {
            o.setStatus(status);
            orderRepo.save(o);
        });
        ra.addFlashAttribute("successMessage", "Đã cập nhật trạng thái đơn #" + id + " → " + status);
        return "redirect:/orders";
    }

    @GetMapping("/inventory")
    public String inventory(Model model) {
        List<Product> products = productRepo.findAll();
        long lowStockCount = products.stream().filter(saleService::isLowStock).count();
        model.addAttribute("products", products);
        model.addAttribute("lowStockCount", lowStockCount);
        return "inventory";
    }

    @PostMapping("/inventory/{id}/restock")
    public String restock(@PathVariable Long id, @RequestParam int amount, RedirectAttributes ra) {
        try {
            Product p = saleService.restock(id, amount);
            ra.addFlashAttribute("successMessage", "Đã nhập thêm +" + amount + " cho \"" + p.getName() + "\".");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/inventory";
    }

    @PostMapping("/inventory/{id}/toggle")
    public String toggleActive(@PathVariable Long id, RedirectAttributes ra) {
        try {
            Product p = saleService.toggleActive(id);
            ra.addFlashAttribute("successMessage", "Đã chuyển trạng thái \"" + p.getName() + "\" sang " + (p.isActive() ? "Đang bán" : "Ngừng bán (BR-02)"));
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/inventory";
    }
}
