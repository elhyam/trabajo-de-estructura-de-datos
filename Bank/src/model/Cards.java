package model;

import java.math.BigDecimal;

public class Cards {
    // Atributos
    private String cardNumber;
    private String cardType;       // e.g. "Crédito", "Débito"
    private BigDecimal totalLimit;
    private BigDecimal amountUsed;
    private BigDecimal available;
    private String accountNumber;  // cuenta asociada

    public Cards() {}

    public Cards(String cardNumber, String cardType, BigDecimal totalLimit, BigDecimal amountUsed, BigDecimal available) {
        this.cardNumber = cardNumber;
        this.cardType = cardType;
        this.totalLimit = totalLimit;
        this.amountUsed = amountUsed;
        this.available = available;
    }

    // getters y setters
    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getCardType() {
        return cardType;
    }

    // alias para mantener compatibilidad con usos previos
    public String getType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public BigDecimal getTotalLimit() {
        return totalLimit;
    }

    public void setTotalLimit(BigDecimal totalLimit) {
        this.totalLimit = totalLimit;
    }

    public BigDecimal getAmountUsed() {
        return amountUsed;
    }

    public void setAmountUsed(BigDecimal amountUsed) {
        this.amountUsed = amountUsed;
    }

    public BigDecimal getAvailable() {
        return available;
    }

    // alias para mostrar "available balance" como pides en vista
    public BigDecimal getAvailableBalance() {
        return available;
    }

    public void setAvailable(BigDecimal available) {
        this.available = available;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    @Override
    public String toString() {
        return "Cards [account=" + accountNumber + ", cardNumber=" + cardNumber + ", type=" + cardType + ", totalLimit="
                + totalLimit + ", amountUsed=" + amountUsed + ", available=" + available + "]";
    }
}