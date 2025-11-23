package com.example.expensecatch.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import java.time.LocalDate;

@Entity
@Table(name = "transactions")
public class Payment {
    @Id
    @Column(name = "payment_id")
    private String paymentId;

    @Column(name = "fk_user_id")
    private String userId;

    @Column(name = "payment_amount")
    private Integer amount;

    @Column(name = "payment_date")
    private LocalDate paymentDate;

    @Column(name = "merchant_name")
    private String merchantName;

    @Column(name = "mcc_code")
    private String merchantCode;

    @Column(name = "exclude_analysis")
    private Boolean excluded;

    // Getter / Setter
    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setDate(LocalDate Date) {
        this.paymentDate = Date;
    }

    public String getMerchantName() {
        return merchantName;
    }

    public void setMerchantName(String MerchantName) {
        this.merchantName = MerchantName;
    }

    public String getMerchantCode() {
        return merchantCode;
    }

    public void setMerchantId(String MerchantId) {
        this.merchantCode = MerchantId;
    }

    public Boolean getExcluded() {
        return excluded;
    }

    public void setExcluded(Boolean excluded) {
        this.excluded = excluded;
    }
} // Payment


