package vn.edu.qnu.flowerpos;

import org.junit.jupiter.api.Test;
import vn.edu.qnu.flowerpos.model.Product;
import vn.edu.qnu.flowerpos.pattern.GiftCustomization;
import vn.edu.qnu.flowerpos.pattern.ShopConfigSingleton;
import vn.edu.qnu.flowerpos.service.GiftSaleService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FlowerPosPatternsAndRulesTest {

    @Test
    void testSingletonReturnsSameInstance() {
        ShopConfigSingleton s1 = ShopConfigSingleton.getInstance();
        ShopConfigSingleton s2 = ShopConfigSingleton.getInstance();
        assertSame(s1, s2, "Singleton phai tra ve dung mot instance duy nhat");
        assertEquals(5, s1.getLowStockThreshold());
    }

    @Test
    void testPrototypeCreatesIndependentCopy() {
        GiftCustomization original = new GiftCustomization("Cao cấp", "Đỏ", "Chúc mừng", new BigDecimal("30000"));
        GiftCustomization cloned = original.copy();

        cloned.setCardMessage("Lời chúc mới");
        cloned.setWrapStyle("Sang trọng");

        assertNotSame(original, cloned);
        assertEquals("Chúc mừng", original.getCardMessage());
        assertEquals("Cao cấp", original.getWrapStyle());
        assertEquals(new BigDecimal("60000"), cloned.getExtraFee());
    }

    @Test
    void testBR01AndBR02Validation() {
        GiftSaleService service = new GiftSaleService(null, null);

        Product inactive = new Product("Hoa cũ", "Moi dip", "Cơ bản", 10, new BigDecimal("100000"), 10, false);
        assertThrows(IllegalStateException.class, () -> service.validateCanAdd(inactive, 1));

        Product low = new Product("Hoa hiếm", "Valentine", "Cao cấp", 20, new BigDecimal("500000"), 3, true);
        assertThrows(IllegalStateException.class, () -> service.validateCanAdd(low, 5));
        assertTrue(service.isLowStock(low));
    }
}
