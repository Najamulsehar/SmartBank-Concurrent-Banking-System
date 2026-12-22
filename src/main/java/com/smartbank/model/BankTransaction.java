
package com.smartbank.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BankTransaction {

    private long transactionId;
    private String transactionReference;
    private String transactionType;
    private Integer senderAccountId;
    private Integer receiverAccountId;
    private BigDecimal amount;
    private String status;
    private String description;
    private LocalDateTime createdAt;

    public BankTransaction() {
    }

    public BankTransaction(long transactionId,
                           String transactionReference,
                           String transactionType,
                           Integer senderAccountId,
                           Integer receiverAccountId,
                           BigDecimal amount,
                           String status,
                           String description,
                           LocalDateTime createdAt) {
        this.transactionId = transactionId;
        this.transactionReference = transactionReference;
        this.transactionType = transactionType;
        this.senderAccountId = senderAccountId;
        this.receiverAccountId = receiverAccountId;
        this.amount = amount;
        this.status = status;
        this.description = description;
        this.createdAt = createdAt;
    }

    public long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(long transactionId) {
        this.transactionId = transactionId;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public Integer getSenderAccountId() {
        return senderAccountId;
    }

    public void setSenderAccountId(Integer senderAccountId) {
        this.senderAccountId = senderAccountId;
    }

    public Integer getReceiverAccountId() {
        return receiverAccountId;
    }

    public void setReceiverAccountId(Integer receiverAccountId) {
        this.receiverAccountId = receiverAccountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
