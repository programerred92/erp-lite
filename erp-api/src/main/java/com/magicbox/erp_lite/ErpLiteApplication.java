package com.magicbox.erp_lite;

import com.magicbox.erp_lite.persistence.mongo.repositories.CatalogRepository;
import com.magicbox.erp_lite.domain.order.OrderId;
import com.magicbox.erp_lite.domain.shared.Email;
import com.magicbox.erp_lite.domain.shared.Money;
import com.magicbox.erp_lite.persistence.mail.adapter.GmailAdapter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.math.BigDecimal;
import java.util.Currency;

@SpringBootApplication
public class ErpLiteApplication implements CommandLineRunner {

    @Autowired
    private GmailAdapter gmailAdapter;
    //private CatalogRepository catalogRepository;

    public static void main(String[] args) {
        SpringApplication.run(ErpLiteApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        //this.catalogRepository.findAll().forEach(System.out::println);
        Email email = Email.of("haprorold@gmail.com");
        OrderId orderId = OrderId.generate();
        String orderNumber = "34RE-7894-964";
        Money money = Money.of(new BigDecimal ("400"), Currency.getInstance("USD"));
        String customerName = "Maria Victoria Aguirre";
        int itemsCount = 4;

        this.gmailAdapter.sendMail(
                email,
                orderId,
                orderNumber,
                customerName,
                money,
                itemsCount
        );
        //this.catalogRepository.findAll().forEach(System.out::println);
    }

}
