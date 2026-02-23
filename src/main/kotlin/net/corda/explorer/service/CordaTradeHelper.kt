package net.corda.explorer.service

import net.corda.core.contracts.Amount
import net.corda.core.identity.CordaX500Name
import net.corda.core.identity.Party
import net.corda.core.messaging.CordaRPCOps
import net.corda.core.utilities.OpaqueBytes
import net.corda.finance.flows.CashIssueFlow
import net.corda.finance.flows.CashPaymentFlow
import net.corda.finance.workflows.getCashBalance
import java.util.*

/**
 * Helper class to bridge Kotlin-based Corda flows to Java code
 */
class CordaTradeHelper(private val rpc: CordaRPCOps) {

    /**
     * Create and execute a trade between buyer and seller
     */
    fun createAndExecuteTrade(
        amount: Amount<Currency>,
        buyerName: CordaX500Name,
        sellerName: CordaX500Name
    ): String {
        try {
            // Get notary identity
            val notaryIdentity = rpc.notaryIdentities().first()
            println("Using notary: ${notaryIdentity.name}")

            // Get buyer party
            val buyer = rpc.wellKnownPartyFromX500Name(buyerName) ?: throw IllegalStateException("Don't know $buyerName")
            
            // Get our identity (seller)
            val ourIdentity = rpc.nodeInfo().legalIdentities.first()
            println("Executing trade as seller: ${ourIdentity.name}")

            // First issue cash if needed
            val cashBalance = rpc.getCashBalance(amount.token)
            println("Current cash balance: $cashBalance")
            
            if (cashBalance.quantity < amount.quantity) {
                println("Issuing additional cash: ${amount.quantity - cashBalance.quantity}")
                val ref = OpaqueBytes.of(1)
                rpc.startFlowDynamic(CashIssueFlow::class.java, amount, ref, notaryIdentity).returnValue.get()
            }

            // Pay cash to buyer
            println("Paying cash to buyer: $buyer")
            val paymentResult = rpc.startFlowDynamic(CashPaymentFlow::class.java, amount, buyer).returnValue.get()
            
            // The result should be a SignedTransaction
            println("Trade executed successfully: ${paymentResult}")
            return paymentResult.toString()
        } catch (e: Exception) {
            println("Error executing trade: ${e.message}")
            e.printStackTrace()
            throw e
        }
    }

    /**
     * Issue cash to a party
     */
    fun issueCash(amount: Amount<Currency>, recipient: Party): String {
        try {
            val notaryIdentity = rpc.notaryIdentities().first()
            val ref = OpaqueBytes.of(1)
            
            val result = rpc.startFlowDynamic(CashIssueFlow::class.java, amount, ref, notaryIdentity).returnValue.get()
            println("Cash issued successfully: ${result}")
            return result.toString()
        } catch (e: Exception) {
            println("Error issuing cash: ${e.message}")
            e.printStackTrace()
            throw e
        }
    }

    /**
     * Pay cash to a party
     */
    fun payCash(amount: Amount<Currency>, recipient: Party): String {
        try {
            val result = rpc.startFlowDynamic(CashPaymentFlow::class.java, amount, recipient).returnValue.get()
            println("Cash paid successfully: ${result}")
            return result.toString()
        } catch (e: Exception) {
            println("Error paying cash: ${e.message}")
            e.printStackTrace()
            throw e
        }
    }

    /**
     * Get cash balance for the current node
     */
    fun getCashBalance(currency: Currency): Amount<Currency> {
        return rpc.getCashBalance(currency)
    }

    /**
     * Check if a party exists on the network
     */
    fun findPartyByName(partyName: CordaX500Name): Party? {
        return rpc.wellKnownPartyFromX500Name(partyName)
    }
}
