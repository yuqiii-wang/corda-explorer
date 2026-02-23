package net.corda.explorer.model;

public class TradeAckRequest {
    private String tradeId; // ID of the trade to acknowledge
    private boolean accept; // Whether to accept the trade
    
    // Getters and setters
    public String getTradeId() {
        return tradeId;
    }
    
    public void setTradeId(String tradeId) {
        this.tradeId = tradeId;
    }
    
    public boolean isAccept() {
        return accept;
    }
    
    public void setAccept(boolean accept) {
        this.accept = accept;
    }
}