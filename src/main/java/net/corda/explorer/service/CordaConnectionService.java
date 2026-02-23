package net.corda.explorer.service;

import net.corda.client.rpc.CordaRPCClient;
import net.corda.client.rpc.CordaRPCConnection;
import net.corda.core.identity.Party;
import net.corda.core.messaging.CordaRPCOps;
import net.corda.core.node.NodeInfo;
import net.corda.core.utilities.NetworkHostAndPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.Objects;

@Service
public class CordaConnectionService {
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
    private CordaTradeHelper tradeHelper;

    @PostConstruct
    public void initialize() {
        try {
            NetworkHostAndPort nodeAddress = new NetworkHostAndPort(host, port);
            CordaRPCClient client = new CordaRPCClient(nodeAddress);
            connection = client.start(username, password);
            proxy = connection.getProxy();
            tradeHelper = new CordaTradeHelper(proxy);
            System.out.println("Successfully connected to Corda node at " + host + ":" + port);
        } catch (Exception e) {
            System.out.println("Warning: Failed to connect to Corda node at " + host + ":" + port);
            System.out.println("Error: " + e.getMessage());
            System.out.println("Application will start without Corda node connection");
        }
    }

    public String connectToNode(String newHost, int newPort, String newUsername, String newPassword) {
        try {
            // Close existing connection if any
            if (connection != null) {
                connection.notifyServerAndClose();
            }

            // Connect to the Corda node with new details
            NetworkHostAndPort nodeAddress = new NetworkHostAndPort(newHost, newPort);
            CordaRPCClient client = new CordaRPCClient(nodeAddress);
            connection = client.start(newUsername, newPassword);
            proxy = connection.getProxy();

            // Update instance variables
            host = newHost;
            username = newUsername;
            password = newPassword;
            port = newPort;

            // Initialize trade helper with new connection
            tradeHelper = new CordaTradeHelper(proxy);

            System.out.println("Successfully connected to Corda node at " + newHost + ":" + newPort);

            // Return node identity
            NodeInfo nodeInfo = proxy.nodeInfo();
            if (nodeInfo != null && !nodeInfo.getLegalIdentities().isEmpty()) {
                return nodeInfo.getLegalIdentities().get(0).getName().toString();
            } else {
                return "Corda node information not available";
            }
        } catch (Exception e) {
            System.out.println("Error connecting to node: " + e.getMessage());
            return "Error connecting to node: " + e.getMessage();
        }
    }

    public CordaRPCOps getProxy() {
        return proxy;
    }

    public CordaTradeHelper getTradeHelper() {
        return tradeHelper;
    }

    public boolean isConnected() {
        return proxy != null;
    }

    @PreDestroy
    public void close() {
        if (connection != null) {
            connection.notifyServerAndClose();
        }
    }

    public String getHost() {
        return host;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public int getPort() {
        return port;
    }
}
