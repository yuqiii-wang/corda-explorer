package net.corda.explorer.service;

import net.corda.core.contracts.ContractState;
import net.corda.core.identity.Party;
import net.corda.core.messaging.CordaRPCOps;
import net.corda.core.node.NodeInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CordaDataService {

    private final CordaConnectionService connectionService;

    @Autowired
    public CordaDataService(CordaConnectionService connectionService) {
        this.connectionService = connectionService;
    }

    public String getNodeInfo() {
        CordaRPCOps proxy = connectionService.getProxy();
        if (proxy == null) {
            return "Corda node connection not available";
        }
        try {
            NodeInfo nodeInfo = proxy.nodeInfo();
            if (nodeInfo != null && !nodeInfo.getLegalIdentities().isEmpty()) {
                return nodeInfo.getLegalIdentities().get(0).getName().toString();
            } else {
                return "Corda node information not available";
            }
        } catch (Exception e) {
            return "Error getting node information: " + e.getMessage();
        }
    }

    public List<String> getTransactions() {
        CordaRPCOps proxy = connectionService.getProxy();
        if (proxy == null) {
            return Collections.emptyList();
        }
        try {
            // Get our node identity
            Party ourIdentity = proxy.nodeInfo().getLegalIdentities().get(0);
            
            // Get real blockchain transactions related to this node
            List<String> blockchainTransactions = proxy.internalVerifiedTransactionsSnapshot().stream()
                    .filter(tx -> {
                        // Check if transaction involves our node
                        try {
                            // Get transaction outputs
                            return tx.getTx().getOutputStates().stream().anyMatch(output -> {
                                // Check if output state is related to our node
                                return output.toString().contains(ourIdentity.getName().toString());
                            });
                        } catch (Exception e) {
                            return false;
                        }
                    })
                    .map(tx -> tx.getId().toString())
                    .collect(Collectors.toList());
            
            return blockchainTransactions;
        } catch (Exception e) {
            System.out.println("Error getting transactions: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<String> getStates() {
        CordaRPCOps proxy = connectionService.getProxy();
        if (proxy == null) {
            return Collections.emptyList();
        }
        try {
            // Get our node identity
            Party ourIdentity = proxy.nodeInfo().getLegalIdentities().get(0);
            String ourNodeName = ourIdentity.getName().toString();
            
            // Return only states related to this node
            return proxy.vaultQuery(ContractState.class).getStates().stream()
                    .map(stateAndRef -> stateAndRef.getState().getData().toString())
                    .filter(stateString -> stateString.contains(ourNodeName))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.out.println("Error getting states: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<String> getNodes() {
        CordaRPCOps proxy = connectionService.getProxy();
        if (proxy == null) {
            return Collections.emptyList();
        }
        try {
            return proxy.networkMapSnapshot().stream()
                    .flatMap(node -> node.getLegalIdentities().stream())
                    .map(identity -> identity.getName().toString())
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.out.println("Error getting nodes: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public Party findPartyByName(String partyNameStr) {
        CordaRPCOps proxy = connectionService.getProxy();
        if (proxy == null) {
            return null;
        }

        try {
            // First try to parse as a full X500 name
            net.corda.core.identity.CordaX500Name partyName = net.corda.core.identity.CordaX500Name.parse(partyNameStr);
            Party party = proxy.wellKnownPartyFromX500Name(partyName);
            if (party != null) {
                return party;
            }
        } catch (Exception e) {
            // If parsing fails, try to find by common name
            System.out.println("Failed to parse full X500 name, trying to find by common name: " + partyNameStr);
        }

        // Try to find by common name (case-insensitive)
        for (NodeInfo node : proxy.networkMapSnapshot()) {
            for (Party identity : node.getLegalIdentities()) {
                String commonName = identity.getName().getCommonName();
                if (commonName != null && commonName.equalsIgnoreCase(partyNameStr)) {
                    return identity;
                }
                // Also try matching the full name string
                if (identity.getName().toString().contains(partyNameStr)) {
                    return identity;
                }
            }
        }

        return null;
    }
}
