package net.corda.explorer.model;

public class TradeRequest {
    private String counterparty; // Legal name of counterparty
    private String tradeType; // issuance or trade
    private String details; // Trade details in JSON format
    
    // Getters and setters
    public String getCounterparty() {
        return counterparty;
    }
    
    public void setCounterparty(String counterparty) {
        this.counterparty = counterparty;
    }
    
    public String getTradeType() {
        return tradeType;
    }
    
    public void setTradeType(String tradeType) {
        this.tradeType = tradeType;
    }
    
    public String getDetails() {
        return details;
    }
    
    public void setDetails(String details) {
        this.details = details;
    }
}