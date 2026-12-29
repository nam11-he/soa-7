package vn.edu.qnu.flowerpos.service;

import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.CartItem;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.qnu.flowerpos.model.GiftCustomization;
import vn.edu.qnu.flowerpos.model.GiftOrder;
import vn.edu.qnu.flowerpos.model.GiftProduct;

@Service
public class GiftSaleService {

    private final OrderManagement<GiftOrder> orderManagement;
    private final UniqueInventory<UniqueInventoryItem> inventory;

    public GiftSaleService(OrderManagement<GiftOrder> orderManagement,
                           UniqueInventory<UniqueInventoryItem> inventory) {
        this.orderManagement = orderManagement;
        this.inventory = inventory;
    }

    @Transactional
    public GiftOrder checkout(Cart cart, UserAccount userAccount, GiftCustomization template) {
        if (cart.isEmpty()) {
            throw new IllegalArgumentException("Gio hang dang trong.");
        }

        for (CartItem item : cart) {
            GiftProduct product = (GiftProduct) item.getProduct();
            if (!product.isActive()) {
                throw new IllegalStateException("San pham da ngung kinh doanh: " + product.getName());
            }
            Quantity requested = item.getQuantity();
            UniqueInventoryItem stock = inventory.findByProduct(product)
                .orElseThrow(() -> new IllegalStateException("Khong tim thay ton kho cho " + product.getName()));
            if (stock.getQuantity().isLessThan(requested)) {
                throw new IllegalStateException("Khong du ton kho cho: " + product.getName());
            }
        }

        GiftCustomization orderCustomization = template.cloneGift();
        GiftOrder order = new GiftOrder(userAccount.getId(), Cash.CASH, orderCustomization);
        cart.addItemsTo(order);
        orderManagement.payOrder(order);
        orderManagement.completeOrder(order);
        cart.clear();
        return order;
    }
}
