package com.banking.account.dto;

public class TransferRequest {
    private String fromAccountNumber;
    private String toAccountNumber;
    private java.math.BigDecimal amount;

    public String getFromAccountNumber() { return fromAccountNumber; }
    public String getToAccountNumber() { return toAccountNumber; }
    public java.math.BigDecimal getAmount() { return amount; }

    public void setFromAccountNumber(String fromAccountNumber) { this.fromAccountNumber = fromAccountNumber; }
    public void setToAccountNumber(String toAccountNumber) { this.toAccountNumber = toAccountNumber; }
    public void setAmount(java.math.BigDecimal amount) { this.amount = amount; }
}