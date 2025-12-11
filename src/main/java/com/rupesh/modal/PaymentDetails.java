package com.rupesh.modal;

import com.rupesh.domain.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDetails {

    private String transactionId;           // Unique ID for the payment transaction
    private String paymentMethod;           // E.g., "Credit Card", "PayPal", "UPI"
    private BigDecimal amount;              // Amount of the payment (use BigDecimal for currency)
    private String currency;                // E.g., "USD", "INR", "EUR"
    private PaymentStatus status;                  // E.g., "SUCCESS", "FAILED", "PENDING"
    private String customerId;              // ID of the customer making the payment
    private LocalDateTime paymentDate;

}