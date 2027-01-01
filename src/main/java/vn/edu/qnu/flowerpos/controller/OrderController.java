package vn.edu.qnu.flowerpos.controller;

import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import vn.edu.qnu.flowerpos.config.ShopConfiguration;
import vn.edu.qnu.flowerpos.model.GiftOrder;

import java.util.List;

@Controller
@RequestMapping("/orders")
@PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
public class OrderController {

    private final OrderManagement<GiftOrder> orderManagement;
    private final ShopConfiguration shopConfig;

    public OrderController(OrderManagement<GiftOrder> orderManagement,
                           ShopConfiguration shopConfig) {
        this.orderManagement = orderManagement;
        this.shopConfig = shopConfig;
    }

    @GetMapping
    public String listOrders(Model model) {
        List<GiftOrder> orders = orderManagement.findBy(OrderStatus.COMPLETED).stream().toList();
        model.addAttribute("orders", orders);
        model.addAttribute("shopName", shopConfig.getShopName());
        return "orders";
    }
}
