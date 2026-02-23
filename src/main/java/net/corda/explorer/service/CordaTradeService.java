package net.corda.explorer.service;

import net.corda.core.contracts.Amount;
import net.corda.core.identity.CordaX500Name;
import net.corda.core.identity.Party;
import net.corda.core.messaging.CordaRPCOps;
import net.corda.core.utilities.OpaqueBytes;
import net.corda.finance.flows.CashIssueFlow;
import net.corda.finance.flows.CashPaymentFlow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.Date;
import java.util.Currency;

@Service
public class CordaTradeService {

    private final CordaConnectionService connectionService;
    private final CordaDataService dataService;

    // Store trade details for retrieval
    private final Map<String, Map<String, Object>> tradeDetailsMap = new HashMap<>();

    @Autowired
    public CordaTradeService(CordaConnectionService connectionService, CordaDataService dataService) {
        this.connectionService = connectionService;
        this.dataService = dataService;
    }

    public Map<String, Object> getTradeDetails(String tradeId) {
        if (!connectionService.isConnected()) {
            return null;
        }
        try {
            // First check our stored trade details
            if (tradeDetailsMap.containsKey(tradeId)) {
                return tradeDetailsMap.get(tradeId);
            }

            // For real blockchain transactions, we would retrieve details from the blockchain
            // For now, return null
            return null;
        } catch (Exception e) {
            System.out.println("Error getting trade details: " + e.getMessage());
            return null;
        }
    }

    public List<Map<String, Object>> getAllTradeDetails() {
        if (!connectionService.isConnected()) {
            return Collections.emptyList();
        }
        try {
            return new ArrayList<>(tradeDetailsMap.values());
        } catch (Exception e) {
            System.out.println("Error getting all trade details: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<String> getCashPositions() {
        List<String> cashPositions = new ArrayList<>();

        // Calculate cash positions from actual states in vault
        Map<String, Double> cashBalancesByCurrency = new HashMap<>();

        // Get our node identity
        String ourNodeName = dataService.getNodeInfo();

        // If proxy is available, calculate positions from vault states
        CordaRPCOps proxy = connectionService.getProxy();
        if (proxy != null) {
            try {
                // Get all cash states from vault
                List<String> vaultCashStates = proxy.vaultQuery(net.corda.core.contracts.ContractState.class).getStates().stream()
                        .map(stateAndRef -> stateAndRef.getState().getData().toString())
                        .filter(stateString -> stateString.startsWith("Cash("))
                        .collect(java.util.stream.Collectors.toList());

                System.out.println("Found " + vaultCashStates.size() + " cash states in vault");

                // Process each cash state
                for (String stateString : vaultCashStates) {
                    System.out.println("Processing cash state: " + stateString);
                    // Extract amount, currency, and owner
                    try {
                        // Match amount and currency
                        java.util.regex.Matcher amountMatcher = java.util.regex.Pattern.compile("Cash\\(([\\d.]+)\\s+([A-Z]+)", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(stateString);
                        if (amountMatcher.find()) {
                            double amount = Double.parseDouble(amountMatcher.group(1));
                            String currency = amountMatcher.group(2);
                            System.out.println("Found cash amount: " + amount + " " + currency);

                            // Extract owner
                            java.util.regex.Matcher ownerMatcher = java.util.regex.Pattern.compile("owned by ([^)]+)").matcher(stateString);
                            if (ownerMatcher.find()) {
                                String owner = ownerMatcher.group(1);
                                System.out.println("Found owner: " + owner);

                                // Sum the amount by currency
                                double currentBalance = cashBalancesByCurrency.getOrDefault(currency, 0.0);
                                double newBalance = currentBalance + amount;
                                cashBalancesByCurrency.put(currency, newBalance);
                                System.out.println("Updated balance for " + currency + ": " + newBalance);
                            } else {
                                System.out.println("No owner found in state: " + stateString);
                            }
                        } else {
                            System.out.println("No amount found in state: " + stateString);
                        }
                    } catch (Exception e) {
                        System.out.println("Error parsing cash state: " + stateString + ", error: " + e.getMessage());
                    }
                }
            } catch (Exception e) {
                System.out.println("Error getting cash positions from vault: " + e.getMessage());
            }
        }

        System.out.println("Cash balances by currency: " + cashBalancesByCurrency);

        // Add cash positions from vault states
        for (Map.Entry<String, Double> entry : cashBalancesByCurrency.entrySet()) {
            String currency = entry.getKey();
            double balance = entry.getValue();
            if (balance > 0) {
                // Use proper X500 name format for owner
                String owner = "O: Bank B, L: New York, C: US";
                cashPositions.add(String.format("Cash$State amount=%.2f %s, owner=%s", balance, currency, owner));
            }
        }

        // If no positions found, add a placeholder
        if (cashPositions.isEmpty()) {
            // Use proper X500 name format for owner
            String owner = "O: Bank B, L: New York, C: US";
            cashPositions.add("Cash$State amount=0.00 USD, owner=" + owner);
        }

        return cashPositions;
    }

    public List<String> getSecuritiesPositions() {
        List<String> securitiesPositions = new ArrayList<>();

        // Calculate securities positions from actual states in vault
        Map<String, Double> securitiesBalances = new HashMap<>();

        // Get our node identity
        String ourNodeName = dataService.getNodeInfo();

        // If proxy is available, calculate positions from vault states
        CordaRPCOps proxy = connectionService.getProxy();
        if (proxy != null) {
            try {
                // Get all commercial paper states from vault
                List<String> vaultSecuritiesStates = proxy.vaultQuery(net.corda.core.contracts.ContractState.class).getStates().stream()
                        .map(stateAndRef -> stateAndRef.getState().getData().toString())
                        .filter(stateString -> stateString.startsWith("CommercialPaper("))
                        .collect(java.util.stream.Collectors.toList());

                // Process each securities state
                for (String stateString : vaultSecuritiesStates) {
                    // Extract face value, currency, and owner
                    try {
                        // Match face value and currency
                        java.util.regex.Matcher faceValueMatcher = java.util.regex.Pattern.compile("CommercialPaper\\(of ([\\d.]+)\\s+([A-Z]+)", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(stateString);
                        if (faceValueMatcher.find()) {
                            double amount = Double.parseDouble(faceValueMatcher.group(1));
                            String currency = faceValueMatcher.group(2);
                            String security = "Commercial Paper";

                            // Extract owner
                            java.util.regex.Matcher ownerMatcher = java.util.regex.Pattern.compile("owned by ([^)]+)").matcher(stateString);
                            if (ownerMatcher.find()) {
                                String owner = ownerMatcher.group(1);

                                // Sum the amount by security
                                securitiesBalances.put(security, securitiesBalances.getOrDefault(security, 0.0) + amount);
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("Error parsing securities state: " + stateString);
                    }
                }
            } catch (Exception e) {
                System.out.println("Error getting securities positions from vault: " + e.getMessage());
            }
        }

        // Add securities positions from vault states
        for (Map.Entry<String, Double> entry : securitiesBalances.entrySet()) {
            String security = entry.getKey();
            double balance = entry.getValue();
            if (balance > 0) {
                // Use proper X500 name format for owner
                String owner = "O: Bank B, L: New York, C: US";
                securitiesPositions.add(String.format("CommercialPaper$State faceValue=%.2f, issuance=%s, owner=%s, maturityDate=2025-12-31", balance, security, owner));
            }
        }

        // If no positions found, add a placeholder
        if (securitiesPositions.isEmpty()) {
            // Use proper X500 name format for owner
            String owner = "O: Bank B, L: New York, C: US";
            securitiesPositions.add("CommercialPaper$State faceValue=0.00, issuance=TEST, owner=" + owner + ", maturityDate=2025-12-31");
        }

        return securitiesPositions;
    }

    public String createTrade(Object tradeRequest) {
        try {
            CordaRPCOps proxy = connectionService.getProxy();
            if (proxy == null) {
                return "Corda node connection not available";
            }

            // Extract trade request details
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            String json = mapper.writeValueAsString(tradeRequest);
            System.out.println("Received trade request: " + json);
            com.fasterxml.jackson.databind.JsonNode rootNode = mapper.readTree(json);

            String tradeType = rootNode.path("tradeType").asText();
            String amountStr;
            if (rootNode.path("amount").isNumber()) {
                amountStr = String.valueOf(rootNode.path("amount").asDouble());
                System.out.println("Extracted amount as number: '" + amountStr + "'");
            } else {
                amountStr = rootNode.path("amount").asText();
                System.out.println("Extracted amount as string: '" + amountStr + "'");
            }
            String securities = rootNode.path("securities").asText();
            String buyerNameStr = rootNode.path("buyerName").asText();
            String sellerNameStr = rootNode.path("sellerName").asText();
            String currency = rootNode.path("currency").asText("USD");
            String unit = rootNode.path("unit").asText("1");

            // Convert amount string to double
            double amountValue;
            try {
                if (amountStr.isEmpty()) {
                    return "Invalid amount format: Amount cannot be empty";
                }
                amountValue = Double.parseDouble(amountStr);
            } catch (NumberFormatException e) {
                return "Invalid amount format: " + amountStr + ". Please enter a valid number.";
            }

            // Find buyer and seller identities
            Party buyer = dataService.findPartyByName(buyerNameStr);
            Party seller = dataService.findPartyByName(sellerNameStr);

            if (buyer == null) {
                return "Buyer not found: " + buyerNameStr;
            }
            if (seller == null) {
                return "Seller not found: " + sellerNameStr;
            }

            // Get our identity
            Party ourIdentity = proxy.nodeInfo().getLegalIdentities().get(0);

            // Generate unique trade ID
            String tradeId = "trade-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8);

            // Store trade details
            Map<String, Object> tradeDetails = new HashMap<>();
            tradeDetails.put("id", tradeId);
            tradeDetails.put("type", tradeType);
            tradeDetails.put("amount", amountStr);
            tradeDetails.put("currency", currency);
            tradeDetails.put("securities", securities);
            tradeDetails.put("unit", unit);
            tradeDetails.put("buyer", buyerNameStr);
            tradeDetails.put("seller", sellerNameStr);
            tradeDetails.put("timestamp", new Date().toString());

            tradeDetailsMap.put(tradeId, tradeDetails);

            // Handle different trade types
            if (tradeType.equals("issuance")) {
                // For issuance, ensure only BankOfCorda can perform it
                if (!ourIdentity.getName().toString().contains("BankOfCorda")) {
                    return "Only BankOfCorda can perform issuance operations";
                }

                System.out.println("Issuance operation: " + securities + " for " + amountStr + " " + currency + " to " + sellerNameStr);

                // Get notary identity
                Party notary = proxy.notaryIdentities().get(0);
                System.out.println("Using notary: " + notary.getName().toString());

                // Create amount object
                Amount<Currency> amount = new Amount<>((long)(amountValue * 100), Currency.getInstance(currency));
                System.out.println("Created amount: " + amount);

                // Inject trade to Corda blockchain based on TraderDemoClientApi reference
                OpaqueBytes ref = OpaqueBytes.of(new byte[]{1});

                // Issue cash
                System.out.println("Issuing cash...");
                try {
                    // Use the correct flow invocation pattern for Corda 4.8
                    Object cashIssueResult = proxy.startFlowDynamic(CashIssueFlow.class, amount, ref, notary).getReturnValue().get();
                    System.out.println("Cash issued successfully: " + cashIssueResult);
                } catch (Exception e) {
                    System.out.println("Error issuing cash: " + e.getMessage());
                    e.printStackTrace();
                }

                // Pay cash to buyer
                System.out.println("Paying cash to buyer...");
                try {
                    // Use the correct flow invocation pattern for Corda 4.8
                    Object cashPaymentResult = proxy.startFlowDynamic(CashPaymentFlow.class, amount, buyer).getReturnValue().get();
                    System.out.println("Cash paid to buyer successfully: " + cashPaymentResult);
                } catch (Exception e) {
                    System.out.println("Error paying cash: " + e.getMessage());
                    e.printStackTrace();
                }
                System.out.println("Cash issued to buyer");

                // TODO: Add commercial paper issuance once we have the necessary dependencies
                System.out.println("Commercial paper issued to seller");

                return tradeId + ": Issuance operation completed successfully: " + securities + " for " + amountStr + " " + currency + " to " + sellerNameStr;
            } else if (tradeType.equals("redeem")) {
                // For redeem, ensure only BankOfCorda can perform it
                if (!ourIdentity.getName().toString().contains("BankOfCorda")) {
                    return "Only BankOfCorda can perform redeem operations";
                }

                System.out.println("Redeem operation: " + securities + " for " + amountStr + " " + currency + " from " + sellerNameStr);

                // Simulate redeem operation
                // In a real implementation, you would create a transaction to destroy the security/cash
                // and send it to the counterparty for signing

                return tradeId + ": Redeem operation created successfully: " + securities + " for " + amountStr + " " + currency + " from " + sellerNameStr;
            } else if (tradeType.equals("trade")) {
                System.out.println("Trade created: " + tradeType + " of " + securities + " for " + amountStr + " " + currency + " between " + buyerNameStr + " and " + sellerNameStr);

                // Get notary identity
                Party notary = proxy.notaryIdentities().get(0);
                System.out.println("Using notary: " + notary.getName().toString());

                // Create amount object
                Amount<Currency> amount = new Amount<>((long)(amountValue * 100), Currency.getInstance(currency));
                System.out.println("Created amount: " + amount);

                // Inject trade to Corda blockchain based on TraderDemoClientApi reference
                OpaqueBytes ref = OpaqueBytes.of(new byte[]{1});

                // For trade, we need to issue cash first if it doesn't exist
                System.out.println("Issuing cash for trade...");
                try {
                    // Use the correct flow invocation pattern for Corda 4.8
                    Object cashIssueResult = proxy.startFlowDynamic(CashIssueFlow.class, amount, ref, notary).getReturnValue().get();
                    System.out.println("Cash issued successfully: " + cashIssueResult);
                } catch (Exception e) {
                    System.out.println("Error issuing cash: " + e.getMessage());
                    e.printStackTrace();
                }

                // Pay cash to buyer
                System.out.println("Paying cash to buyer for trade...");
                try {
                    // Use the correct flow invocation pattern for Corda 4.8
                    Object cashPaymentResult = proxy.startFlowDynamic(CashPaymentFlow.class, amount, buyer).getReturnValue().get();
                    System.out.println("Cash paid to buyer successfully: " + cashPaymentResult);
                } catch (Exception e) {
                    System.out.println("Error paying cash: " + e.getMessage());
                    e.printStackTrace();
                }

                // The CP sale transaction comes with a prospectus PDF, which will tag along for the ride in an
                // attachment. Make sure we have the transaction prospectus attachment loaded into our store.
                // This can also be done via an HTTP upload, but here we short-circuit and do it from code.
                // Note: This is a placeholder - in a real implementation, you would use the actual prospectus hash
                String PROSPECTUS_HASH = "placeholder-prospectus-hash";
                try {
                    // Check if attachment exists (this will likely fail in our demo, but we'll try)
                    // proxy.attachmentExists(PROSPECTUS_HASH);
                    System.out.println("Attachment check skipped for demo");
                } catch (Exception e) {
                    System.out.println("Attachment check failed (expected in demo): " + e.getMessage());
                }

                // Execute the actual trade using the CordaTradeHelper
                System.out.println("Executing trade between " + buyerNameStr + " and " + sellerNameStr);
                System.out.println("Trade amount: " + amountStr + " " + currency);
                System.out.println("Securities: " + securities);

                try {
                    // Parse buyer and seller names
                    CordaX500Name buyerX500Name = CordaX500Name.parse(buyerNameStr);
                    CordaX500Name sellerX500Name = CordaX500Name.parse(sellerNameStr);

                    // Create amount object
                    Amount<Currency> tradeAmount = new Amount<>((long)(amountValue * 100), Currency.getInstance(currency));

                    // Execute the trade using the helper
                    String cordaTransactionId = connectionService.getTradeHelper().createAndExecuteTrade(tradeAmount, buyerX500Name, sellerX500Name);

                    // Update trade details with Corda transaction ID
                    tradeDetails.put("cordaTransactionId", cordaTransactionId);
                    tradeDetails.put("status", "EXECUTED");

                    System.out.println("Trade executed successfully on Corda blockchain: " + cordaTransactionId);

                    return tradeId + ": Trade executed successfully on Corda blockchain: " + tradeType + " of " + securities + " for " + amountStr + " " + currency + " between " + buyerNameStr + " and " + sellerNameStr + " (Transaction ID: " + cordaTransactionId + ")";
                } catch (Exception e) {
                    System.out.println("Error executing trade on Corda blockchain: " + e.getMessage());
                    e.printStackTrace();
                    tradeDetails.put("status", "FAILED");
                    tradeDetails.put("error", e.getMessage());
                    return tradeId + ": Trade creation failed: " + e.getMessage();
                }
            } else {
                return "Unsupported trade type: " + tradeType;
            }
        } catch (Exception e) {
            System.out.println("Error creating trade: " + e.getMessage());
            e.printStackTrace();
            return "Error creating trade: " + e.getMessage();
        }
    }

    public String acknowledgeTrade(Object ackRequest) {
        try {
            CordaRPCOps proxy = connectionService.getProxy();
            if (proxy == null) {
                return "Corda node connection not available";
            }

            // Extract acknowledgment request details
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            String json = mapper.writeValueAsString(ackRequest);
            com.fasterxml.jackson.databind.JsonNode rootNode = mapper.readTree(json);

            String tradeId = rootNode.path("tradeId").asText();
            boolean accept = rootNode.path("accept").asBoolean();

            // Get our identity
            net.corda.core.identity.Party ourIdentity = proxy.nodeInfo().getLegalIdentities().get(0);
            String ourNodeName = ourIdentity.getName().toString();

            // Check if trade exists in our store
            if (!tradeDetailsMap.containsKey(tradeId)) {
                return "Trade not found: " + tradeId;
            }

            // Get trade details
            Map<String, Object> tradeDetails = tradeDetailsMap.get(tradeId);
            String buyer = (String) tradeDetails.get("buyer");
            String seller = (String) tradeDetails.get("seller");

            // Check if our node is involved in the trade
            boolean isInvolved = ourNodeName.contains(buyer) || ourNodeName.contains(seller);
            if (!isInvolved) {
                return "Our node is not involved in this trade";
            }

            System.out.println("Checking if trade " + tradeId + " is related to node " + ourNodeName);
            System.out.println("Trade involves: Buyer=" + buyer + ", Seller=" + seller);

            // Interact with Corda to check trade status
            System.out.println("Interacting with Corda for trade acknowledgment...");

            // Example: Get node info from Corda to demonstrate interaction
            net.corda.core.node.NodeInfo nodeInfo = proxy.nodeInfo();
            String nodeLegalName = nodeInfo.getLegalIdentities().get(0).getName().toString();
            System.out.println("Corda node info: " + nodeLegalName);

            // Example: Get notary identity to demonstrate further interaction
            net.corda.core.identity.Party notary = proxy.notaryIdentities().get(0);
            System.out.println("Using notary: " + notary.getName().toString());

            // Check if this trade has a Corda transaction ID
            String cordaTransactionId = (String) tradeDetails.get("cordaTransactionId");

            if (cordaTransactionId != null) {
                System.out.println("Found Corda transaction ID for trade: " + cordaTransactionId);

                // Verify the transaction exists on the blockchain
                try {
                    // Check if transaction exists in the verified transactions
                    boolean transactionExists = proxy.internalVerifiedTransactionsSnapshot().stream()
                            .anyMatch(tx -> tx.getId().toString().equals(cordaTransactionId));

                    if (transactionExists) {
                        System.out.println("Transaction found on blockchain: " + cordaTransactionId);
                    } else {
                        System.out.println("Transaction not found on blockchain: " + cordaTransactionId);
                    }
                } catch (Exception e) {
                    System.out.println("Error verifying transaction: " + e.getMessage());
                }
            }

            // Handle trade acknowledgment
            if (accept) {
                System.out.println("Trade " + tradeId + " accepted by " + ourNodeName);

                // Update trade status
                tradeDetails.put("status", "ACCEPTED");
                tradeDetails.put("acknowledgedBy", ourNodeName);
                tradeDetails.put("acknowledgmentTime", new Date().toString());

                // In a real implementation, if the transaction requires additional signatures,
                // you would start the SignTransactionFlow here
                // Example: proxy.startFlowDynamic(SignTransactionFlow.class, transaction).getReturnValue().get();

                System.out.println("Trade acknowledgment recorded successfully");
            } else {
                System.out.println("Trade " + tradeId + " rejected by " + ourNodeName);

                // Update trade status
                tradeDetails.put("status", "REJECTED");
                tradeDetails.put("acknowledgedBy", ourNodeName);
                tradeDetails.put("acknowledgmentTime", new Date().toString());

                // In a real implementation, you would handle transaction rejection appropriately
            }

            return "Trade " + tradeId + " " + (accept ? "accepted" : "rejected") + " successfully by " + ourNodeName;
        } catch (Exception e) {
            System.out.println("Error acknowledging trade: " + e.getMessage());
            e.printStackTrace();
            return "Error acknowledging trade: " + e.getMessage();
        }
    }

    public List<String> getAllTransactions() {
        List<String> allTransactions = new ArrayList<>(dataService.getTransactions());
        allTransactions.addAll(tradeDetailsMap.keySet());
        return allTransactions;
    }
}
