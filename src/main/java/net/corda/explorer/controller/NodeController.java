package net.corda.explorer.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import net.corda.explorer.service.CordaService;
import net.corda.explorer.model.TradeRequest;
import net.corda.explorer.model.TradeAckRequest;
import net.corda.explorer.model.LoginRequest;

@RestController
@RequestMapping("/api")
public class NodeController {
    @Autowired
    private CordaService cordaService;

    @GetMapping("/me")
    public String whoAmI() {
        return cordaService.getNodeInfo();
    }

    @GetMapping("/transactions")
    public List<String> getTransactions() {
        return cordaService.getTransactions();
    }

    @GetMapping("/states")
    public List<String> getStates() {
        return cordaService.getStates();
    }
    
    @GetMapping("/cash")
    public List<String> getCashPositions() {
        return cordaService.getCashPositions();
    }
    
    @GetMapping("/securities")
    public List<String> getSecuritiesPositions() {
        return cordaService.getSecuritiesPositions();
    }
    
    @GetMapping("/nodes")
    public List<String> getNodes() {
        return cordaService.getNodes();
    }
    
    @PostMapping("/select-identity")
    public String selectIdentity(@RequestBody String propertiesPath) {
        return cordaService.selectIdentity(propertiesPath);
    }
    
    @PostMapping("/login")
    public String login(@RequestBody LoginRequest loginRequest) {
        return cordaService.login(loginRequest);
    }
    
    @PostMapping("/create-trade")
    public String createTrade(@RequestBody Object tradeRequest) {
        return cordaService.createTrade(tradeRequest);
    }
    
    @PostMapping("/acknowledge-trade")
    public String acknowledgeTrade(@RequestBody TradeAckRequest ackRequest) {
        return cordaService.acknowledgeTrade(ackRequest);
    }
    
    @GetMapping("/trade-details/{tradeId}")
    public Map<String, Object> getTradeDetails(@PathVariable String tradeId) {
        return cordaService.getTradeDetails(tradeId);
    }
    
    @GetMapping("/trade-details")
    public List<Map<String, Object>> getAllTradeDetails() {
        return cordaService.getAllTradeDetails();
    }
}