package com.paysmpoint.ppservice.domain;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WalletTransaction {
    private Long walletTransactionIdx;
    private Long walletIdx;
    private Long paymentRequestIdx;
    private String transactionType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String description;
    private String createdBy;
    private LocalDateTime createdAt;
}