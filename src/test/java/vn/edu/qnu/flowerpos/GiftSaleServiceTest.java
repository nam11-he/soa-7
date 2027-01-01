package vn.edu.qnu.flowerpos;

import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import vn.edu.qnu.flowerpos.config.ShopConfiguration;
import vn.edu.qnu.flowerpos.model.GiftCustomization;
import vn.edu.qnu.flowerpos.model.GiftOrder;
import vn.edu.qnu.flowerpos.model.GiftProduct;
import vn.edu.qnu.flowerpos.service.GiftSaleService;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GiftSaleServiceTest {

    @Test
    void prototypeCloneCreatesIndependentCopy() {
        GiftCustomization original = new GiftCustomization("Sinh nhat", "Co ban", "Chuc mung", BigDecimal.ZERO);
        GiftCustomization copy = original.cloneGift();
        copy.setGiftMessage("Loi nhan rieng");
        copy.setWrappingStyle("Cao cap");

        assertEquals("Chuc mung", original.getGiftMessage());
        assertEquals("Co ban", original.getWrappingStyle());
        assertEquals("Loi nhan rieng", copy.getGiftMessage());
        assertEquals("Cao cap", copy.getWrappingStyle());
    }

    @Test
    void shopConfigurationProvidesExpectedDefaults() {
        ShopConfiguration config = new ShopConfiguration();
        assertEquals(5, config.getLowStockThreshold());
        assertEquals(new BigDecimal("25000"), config.getPremiumWrapFee());
        assertNotNull(config.getShopName());
    }

    @Test
    void checkoutRejectsEmptyCart() {
        OrderManagement<GiftOrder> orderManagement = mock(OrderManagement.class);
        UniqueInventory<UniqueInventoryItem> inventory = mock(UniqueInventory.class);
        UserAccount user = mock(UserAccount.class);

        GiftSaleService service = new GiftSaleService(orderManagement, inventory);
        Cart cart = new Cart();
        GiftCustomization template = new GiftCustomization("Sinh nhat", "Co ban", "Hi", BigDecimal.ZERO);

        assertThrows(IllegalArgumentException.class, () -> service.checkout(cart, user, template));
        verify(orderManagement, never()).payOrder(any());
    }

    @Test
    void checkoutRejectsInactiveProduct() {
        OrderManagement<GiftOrder> orderManagement = mock(OrderManagement.class);
        UniqueInventory<UniqueInventoryItem> inventory = mock(UniqueInventory.class);
        UserAccount user = mock(UserAccount.class);

        GiftProduct inactive = new GiftProduct("Hoa Tet", Money.of(300000, "EUR"), "Tet", "Gio", 30);
        inactive.setActive(false);

        Cart cart = new Cart();
        cart.addOrUpdateItem(inactive, Quantity.of(1));

        GiftSaleService service = new GiftSaleService(orderManagement, inventory);
        GiftCustomization template = new GiftCustomization("Tet", "Co ban", "Chuc mung", BigDecimal.ZERO);

        assertThrows(IllegalStateException.class, () -> service.checkout(cart, user, template));
        verify(orderManagement, never()).payOrder(any());
    }

    @Test
    void checkoutRejectsInsufficientStock() {
        OrderManagement<GiftOrder> orderManagement = mock(OrderManagement.class);
        UniqueInventory<UniqueInventoryItem> inventory = mock(UniqueInventory.class);
        UserAccount user = mock(UserAccount.class);

        GiftProduct product = new GiftProduct("Lan Ho Diep", Money.of(950000, "EUR"), "Khai truong", "Chau", 45);
        when(inventory.findByProduct(product)).thenReturn(Optional.of(new UniqueInventoryItem(product, Quantity.of(2))));

        Cart cart = new Cart();
        cart.addOrUpdateItem(product, Quantity.of(5));

        GiftSaleService service = new GiftSaleService(orderManagement, inventory);
        GiftCustomization template = new GiftCustomization("Khai truong", "Cao cap", "Hong phat", new BigDecimal("25000"));

        assertThrows(IllegalStateException.class, () -> service.checkout(cart, user, template));
        verify(orderManagement, never()).payOrder(any());
        verify(orderManagement, never()).completeOrder(any());
    }

    @Test
    void checkoutSucceedsAndClearsCart() {
        OrderManagement<GiftOrder> orderManagement = mock(OrderManagement.class);
        UniqueInventory<UniqueInventoryItem> inventory = mock(UniqueInventory.class);
        UserAccount user = mock(UserAccount.class);
        when(user.getId()).thenReturn(mock(UserAccount.UserAccountIdentifier.class));

        GiftProduct product = new GiftProduct("Bo Hong Do", Money.of(350000, "EUR"), "Sinh nhat", "Kraft", 20);
        when(inventory.findByProduct(product)).thenReturn(Optional.of(new UniqueInventoryItem(product, Quantity.of(10))));

        Cart cart = new Cart();
        cart.addOrUpdateItem(product, Quantity.of(2));

        GiftSaleService service = new GiftSaleService(orderManagement, inventory);
        GiftCustomization template = new GiftCustomization("Sinh nhat", "Cao cap", "Happy Birthday", new BigDecimal("25000"));

        GiftOrder order = service.checkout(cart, user, template);

        assertEquals("Happy Birthday", order.getGiftMessage());
        assertEquals("Cao cap", order.getRequestedWrapping());
        assertEquals("Sinh nhat", order.getTargetOccasion());
        assertTrue(cart.isEmpty());
        verify(orderManagement, times(1)).payOrder(order);
        verify(orderManagement, times(1)).completeOrder(order);
    }
}
