package net.corda.explorer.service;

import net.corda.client.rpc.CordaRPCClient;
import net.corda.client.rpc.CordaRPCConnection;
import net.corda.core.contracts.ContractState;
import net.corda.core.messaging.CordaRPCOps;
import net.corda.core.node.NodeInfo;
import net.corda.core.transactions.SignedTransaction;
import net.corda.core.utilities.NetworkHostAndPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CordaService {
    @Value("${config.rpc.host}")
    private String host;
    @Value("${config.rpc.username}")
    private String username;
    @Value("${config.rpc.password}")
    private String password;
    @Value("${config.rpc.port}")
    private int port;

    private CordaRPCConnection connection;
    private CordaRPCOps proxy;

    @PostConstruct
    public void initialize() {
        try {
            NetworkHostAndPort nodeAddress = new NetworkHostAndPort(host, port);
            CordaRPCClient client = new CordaRPCClient(nodeAddress);
            connection = client.start(username, password);
            proxy = connection.getProxy();
            System.out.println("Successfully connected to Corda node at " + host + ":" + port);
        } catch (Exception e) {
            System.out.println("Warning: Failed to connect to Corda node at " + host + ":" + port);
            System.out.println("Error: " + e.getMessage());
            System.out.println("Application will start without Corda node connection");
        }
    }

    public String getNodeInfo() {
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
        if (proxy == null) {
            return Collections.emptyList();
        }
        try {
            return proxy.internalVerifiedTransactionsSnapshot().stream()
                    .map(tx -> tx.getId().toString())
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.out.println("Error getting transactions: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<String> getStates() {
        if (proxy == null) {
            return Collections.emptyList();
        }
        try {
            return proxy.vaultQuery(ContractState.class).getStates().stream()
                    .map(stateAndRef -> stateAndRef.getState().getData().toString())
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.out.println("Error getting states: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @PreDestroy
    public void close() {
        if (connection != null) {
            connection.notifyServerAndClose();
        }
    }
}
