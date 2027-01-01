package vn.edu.qnu.flowerpos.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.qnu.flowerpos.model.*;
import vn.edu.qnu.flowerpos.pattern.GiftCustomization;
import vn.edu.qnu.flowerpos.pattern.ShopConfigSingleton;
import vn.edu.qnu.flowerpos.repository.ProductRepository;
import vn.edu.qnu.flowerpos.repository.ShopOrderRepository;

import java.util.List;

@Service
public class GiftSaleService {

    private final ProductRepository productRepository;
    private final ShopOrderRepository orderRepository;

    public GiftSaleService(ProductRepository productRepository, ShopOrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    public void validateCanAdd(Product product, int requestedQty) {
        if (product == null) {
            throw new IllegalArgumentException("Không tìm thấy sản phẩm.");
        }
        // BR-02: Chan san pham ngung kinh doanh
        if (!product.isActive()) {
            throw new IllegalStateException("BR-02: Sản phẩm "" + product.getName() + "" đã ngừng kinh doanh.");
        }
        if (requestedQty <= 0) {
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0.");
        }
        // BR-01: Chan vuot ton kho
        if (requestedQty > product.getStockQuantity()) {
            throw new IllegalStateException("BR-01: Không đủ tồn kho cho "" + product.getName()
                    + "" (yêu cầu: " + requestedQty + ", còn lại: " + product.getStockQuantity() + ").");
        }
    }

    @Transactional
    public ShopOrder checkout(String username, String customerName, String channel, List<CartLine> cartLines) {
        if (cartLines == null || cartLines.isEmpty()) {
            throw new IllegalStateException("Giỏ hàng đang trống.");
        }

        ShopOrder order = new ShopOrder(username, customerName, channel);

        for (CartLine line : cartLines) {
            Product product = productRepository.findById(line.getProduct().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm ID " + line.getProduct().getId()));

            validateCanAdd(product, line.getQuantity());

            // Tru ton kho
            product.setStockQuantity(product.getStockQuantity() - line.getQuantity());
            productRepository.save(product);

            // Prototype Pattern: nhan ban cau hinh goi qua truoc khi luu vao OrderItem
            GiftCustomization cloned = line.getCustomization().copy();
            OrderItem item = new OrderItem(
                    product.getId(),
                    product.getName(),
                    line.getQuantity(),
                    product.getPrice(),
                    cloned.getWrapStyle(),
                    cloned.getRibbonColor(),
                    cloned.getCardMessage(),
                    cloned.getExtraFee()
            );
            order.addItem(item);
        }

        return orderRepository.save(order);
    }

    @Transactional
    public Product restock(Long productId, int addQty) {
        if (addQty <= 0) {
            throw new IllegalArgumentException("Số lượng nhập thêm phải lớn hơn 0.");
        }
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm."));
        product.setStockQuantity(product.getStockQuantity() + addQty);
        return productRepository.save(product);
    }

    @Transactional
    public Product toggleActive(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm."));
        product.setActive(!product.isActive());
        return productRepository.save(product);
    }

    public boolean isLowStock(Product product) {
        return product.isActive() && product.getStockQuantity() <= ShopConfigSingleton.getInstance().getLowStockThreshold();
    }
}
