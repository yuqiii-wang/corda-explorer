package net.corda.explorer.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import net.corda.explorer.service.CordaService;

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
}
