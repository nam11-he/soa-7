package vn.edu.qnu.flowerpos.model;

import jakarta.persistence.Entity;
import org.salespointframework.order.Order;
import org.salespointframework.payment.PaymentMethod;
import org.salespointframework.useraccount.UserAccount;

@Entity
public class GiftOrder extends Order {

    private String giftMessage;
    private String requestedWrapping;
    private String targetOccasion;

    protected GiftOrder() {}

    public GiftOrder(UserAccount.UserAccountIdentifier userAccountId,
                     PaymentMethod paymentMethod,
                     GiftCustomization customization) {
        super(userAccountId, paymentMethod);
        this.giftMessage = customization.getGiftMessage();
        this.requestedWrapping = customization.getWrappingStyle();
        this.targetOccasion = customization.getOccasion();
    }

    public String getGiftMessage() { return giftMessage; }
    public String getRequestedWrapping() { return requestedWrapping; }
    public String getTargetOccasion() { return targetOccasion; }
}
