package com.magicbox.erp_lite.domain.ports;

import com.magicbox.erp_lite.domain.order.OrderId;
import com.magicbox.erp_lite.domain.shared.Email;
import com.magicbox.erp_lite.domain.shared.Money;

public interface OrderConfirmEmailService {

    void sendMail(
            Email email,
            OrderId orderId,
            String orderNumber,
            String customerName,
            Money money,
            Integer itemsCount
            );
}
