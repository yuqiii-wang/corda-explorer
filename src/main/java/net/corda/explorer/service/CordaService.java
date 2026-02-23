package net.corda.explorer.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class CordaService {

    private final CordaConnectionService connectionService;
    private final CordaDataService dataService;
    private final CordaTradeService tradeService;

    @Autowired
    public CordaService(CordaConnectionService connectionService, CordaDataService dataService, CordaTradeService tradeService) {
        this.connectionService = connectionService;
        this.dataService = dataService;
        this.tradeService = tradeService;
    }

    // Node info methods
    public String getNodeInfo() {
        return dataService.getNodeInfo();
    }

    public List<String> getNodes() {
        return dataService.getNodes();
    }

    // Transaction methods
    public List<String> getTransactions() {
        return tradeService.getAllTransactions();
    }

    public Map<String, Object> getTradeDetails(String tradeId) {
        return tradeService.getTradeDetails(tradeId);
    }

    public List<Map<String, Object>> getAllTradeDetails() {
        return tradeService.getAllTradeDetails();
    }

    // State methods
    public List<String> getStates() {
        return dataService.getStates();
    }

    public List<String> getCashPositions() {
        return tradeService.getCashPositions();
    }

    public List<String> getSecuritiesPositions() {
        return tradeService.getSecuritiesPositions();
    }

    // Connection methods
    public String selectIdentity(String propertiesPath) {
        try {
            // Parse the properties file path and line range
            // Expected format: e:\corda\corda-explorer\src\main\resources\application.properties#L1-4
            String filePath = propertiesPath.split("#L")[0];

            // Read the properties file
            java.util.Properties properties = new java.util.Properties();
            java.io.FileInputStream fis = new java.io.FileInputStream(filePath);
            properties.load(fis);
            fis.close();

            // Extract RPC connection details
            String host = properties.getProperty("config.rpc.host");
            String username = properties.getProperty("config.rpc.username");
            String password = properties.getProperty("config.rpc.password");
            int port = Integer.parseInt(properties.getProperty("config.rpc.port"));

            return connectionService.connectToNode(host, port, username, password);
        } catch (Exception e) {
            System.out.println("Error selecting identity: " + e.getMessage());
            return "Error selecting identity: " + e.getMessage();
        }
    }

    public String login(net.corda.explorer.model.LoginRequest loginRequest) {
        try {
            return connectionService.connectToNode(
                loginRequest.getHost(),
                loginRequest.getPort(),
                loginRequest.getUsername(),
                loginRequest.getPassword()
            );
        } catch (Exception e) {
            System.out.println("Error logging in: " + e.getMessage());
            return "Error logging in: " + e.getMessage();
        }
    }

    // Trade methods
    public String createTrade(Object tradeRequest) {
        return tradeService.createTrade(tradeRequest);
    }

    public String acknowledgeTrade(Object ackRequest) {
        return tradeService.acknowledgeTrade(ackRequest);
    }
}
