package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Balance {
    // Atributos
    private LocalDate date;
    private String description;
    private BigDecimal cashIn;
    private BigDecimal cashOut;
    private BigDecimal balance;        // saldo después del movimiento
    private String accountNumber;     // cuenta asociada

    public Balance() {}

    public Balance(LocalDate date, String description, BigDecimal cashIn, BigDecimal cashOut, BigDecimal balance) {
        this.date = date;
        this.description = description;
        this.cashIn = cashIn;
        this.cashOut = cashOut;
        this.balance = balance;
    }

    // Constructor con cuenta
    public Balance(LocalDate date, String description, BigDecimal cashIn, BigDecimal cashOut, BigDecimal balance, String accountNumber) {
        this(date, description, cashIn, cashOut, balance);
        this.accountNumber = accountNumber;
    }

    // Getters y setters
    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getCashIn() {
        return cashIn;
    }

    public void setCashIn(BigDecimal cashIn) {
        this.cashIn = cashIn;
    }

    public BigDecimal getCashOut() {
        return cashOut;
    }

    public void setCashOut(BigDecimal cashOut) {
        this.cashOut = cashOut;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    @Override
    public String toString() {
        return "Balance [date=" + date + ", description=" + description + ", cashIn=" + cashIn + ", cashOut=" + cashOut
                + ", balance=" + balance + ", account=" + accountNumber + "]";
    }
}