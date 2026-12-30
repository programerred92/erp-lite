package com.magicbox.erp_lite.persistence.mail.adapter;

import com.magicbox.erp_lite.domain.exceptions.BusinessException;
import com.magicbox.erp_lite.domain.order.OrderId;
import com.magicbox.erp_lite.domain.ports.OrderConfirmEmailService;
import com.magicbox.erp_lite.domain.shared.Email;
import com.magicbox.erp_lite.domain.shared.Money;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class GmailAdapter implements OrderConfirmEmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("classpath:templates/email-order-confirm-template.html")
    private Resource emailTemplate;

    @Value("${email.company:ERP Lite}")
    private String companyName;

    @Override
    public void sendMail(
            Email email,
            OrderId orderId,
            String orderNumber,
            String customerName,
            Money money,
            Integer itemsCount) {
        try{
            MimeMessage mimeMessage = this.mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage,true);

            helper.setFrom(fromEmail);
            helper.setTo(email.value());
            helper.setSubject("Order: "+ orderNumber + " confirmed");

            final var html = this.buildHtmlContent(
                    orderNumber,
                    orderId,
                    money,
                    customerName,
                    itemsCount
            );

            helper.setText(html,true);
            this.mailSender.send(mimeMessage);

            log.info("Order confirm email sent to: {} for order: {} successfully", email.value(), orderNumber);
        }catch (MessagingException e){
            log.error("Error sending email", e);
            throw new RuntimeException(e);
        }
    }

    private String buildHtmlContent(
            String orderNumber,
            OrderId orderId,
            Money totalAmount,
            String customerName,
            int itemsCount
    ) {
        try {
            String template = emailTemplate.getContentAsString(StandardCharsets.UTF_8);

            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            String formattedDate = now.format(formatter);

            String currentYear = String.valueOf(now.getYear());

            return template
                    .replace("{{orderNumber}}", orderNumber)
                    .replace("{{orderId}}", orderId.value().toString())
                    .replace("{{orderDate}}", formattedDate)
                    .replace("{{customerName}}", customerName)
                    .replace("{{itemsCount}}", String.valueOf(itemsCount))
                    .replace("{{totalAmount}}", totalAmount.amount().toString())
                    .replace("{{currency}}", totalAmount.currency().getCurrencyCode())
                    .replace("{{year}}", currentYear)
                    .replace("{{companyName}}", companyName);

        } catch (IOException e) {
            log.error("Error loading email template", e);
            throw new RuntimeException("Failed to load email template", e);
        }
    }

}
