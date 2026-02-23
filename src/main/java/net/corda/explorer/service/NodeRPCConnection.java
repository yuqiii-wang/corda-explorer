package net.corda.explorer.service;

import net.corda.client.rpc.CordaRPCClient;
import net.corda.client.rpc.CordaRPCConnection;
import net.corda.core.messaging.CordaRPCOps;
import net.corda.core.utilities.NetworkHostAndPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Component
public class NodeRPCConnection {

    private static final Logger logger = LoggerFactory.getLogger(NodeRPCConnection.class);

    @Value("${config.rpc.host}")
    private String host;

    @Value("${config.rpc.port}")
    private int rpcPort;

    @Value("${config.rpc.username}")
    private String username;

    @Value("${config.rpc.password}")
    private String password;

    private CordaRPCConnection rpcConnection;
    private CordaRPCOps rpcOps;

    @PostConstruct
    public void initialiseNodeRPCConnection() {
        try {
            NetworkHostAndPort rpcAddress = new NetworkHostAndPort(host, rpcPort);
            CordaRPCClient rpcClient = new CordaRPCClient(rpcAddress);
            rpcConnection = rpcClient.start(username, password);
            rpcOps = rpcConnection.getProxy();
            logger.info("Connected to node via RPC: {}", rpcAddress);
        } catch (Exception e) {
            logger.error("Failed to connect to node via RPC", e);
            logger.warn("Application will start without Corda node connection");
            // Don't throw exception - allow application to start
        }
    }

    @PreDestroy
    public void close() {
        if (rpcConnection != null) {
            rpcConnection.close();
            logger.info("Disconnected from node via RPC");
        }
    }

    public CordaRPCOps getProxy() {
        return rpcOps;
    }
}
