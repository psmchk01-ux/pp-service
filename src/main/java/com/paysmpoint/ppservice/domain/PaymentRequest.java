package com.paysmpoint.ppservice.domain;


import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentRequest {
    private Long paymentRequestIdx;
    private Long memberIdx;
    private BigDecimal amount;
    private String payStatus;
    private String pgProvider;
    private String pgTid;
    private LocalDateTime requestedAt;
    private LocalDateTime approvedAt;
    private String failReason;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String status;
}