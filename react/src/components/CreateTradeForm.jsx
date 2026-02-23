import { useState, useEffect } from 'react'

function CreateTradeForm({ onSubmit, loading, nodes, selfNode }) {
  const [tradeType, setTradeType] = useState('trade')
  const [amount, setAmount] = useState('1000')
  const [securities, setSecurities] = useState('CommercialPaper')
  const [buyerName, setBuyerName] = useState('')
  const [sellerName, setSellerName] = useState('')
  const [currency, setCurrency] = useState('USD')
  const [unit, setUnit] = useState('1')

  // Check if current node is BankOfCorda
  const isBankOfCorda = selfNode && selfNode.includes('BankOfCorda')
  
  // Check if current node is a notary
  const isNotary = selfNode && selfNode.includes('Notary')



  // Update form when trade type changes
  useEffect(() => {
    if (selfNode) {
      // For issuance and redeem, set issuer to selfNode and recipient to first non-self node if available
      if (tradeType === 'issuance' || tradeType === 'redeem') {
        setBuyerName(selfNode)
        // Find first non-self node for recipient
        const firstNonSelfNode = nodes.find(node => node !== selfNode)
        if (firstNonSelfNode) {
          setSellerName(firstNonSelfNode)
        }
      }
    }
  }, [tradeType, selfNode, nodes])

  // Handle buyer change - if buyer is not self, set seller to self
  const handleBuyerChange = (e) => {
    const newBuyer = e.target.value
    setBuyerName(newBuyer)
    if (newBuyer !== selfNode) {
      setSellerName(selfNode)
    }
  }

  // Handle seller change - if seller is not self, set buyer to self
  const handleSellerChange = (e) => {
    const newSeller = e.target.value
    setSellerName(newSeller)
    if (newSeller !== selfNode) {
      setBuyerName(selfNode)
    }
  }

  // Initialize form with self node as buyer and first non-self node as seller
  useEffect(() => {
    if (selfNode && nodes && nodes.length > 0) {
      setBuyerName(selfNode)
      // Find first non-self node for seller
      const firstNonSelfNode = nodes.find(node => node !== selfNode)
      if (firstNonSelfNode) {
        setSellerName(firstNonSelfNode)
      } else {
        // If no other nodes, set seller to self (will be blocked by validation)
        setSellerName(selfNode)
      }
    }
  }, [selfNode, nodes])

  const handleSubmit = async (e) => {
    e.preventDefault()
    
    // Prevent self-self trade/issuance
    if (buyerName === sellerName) {
      alert('Cannot create trade with the same buyer and seller')
      return
    }
    
    // Validate amount
    if (!amount || amount.trim() === '') {
      alert('Amount cannot be empty')
      return
    }
    
    // Validate amount is a number
    if (isNaN(parseFloat(amount))) {
      alert('Amount must be a valid number')
      return
    }
    
    await onSubmit({ tradeType, amount, securities, buyerName, sellerName, currency, unit })
  }

  return (
    <div className="card">
      {isNotary ? (
        <div className="notary-message">
          <p>Notary nodes cannot participate in any trade or issuance operations.</p>
        </div>
      ) : (
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Trade Type:</label>
            <select
              value={tradeType}
              onChange={(e) => setTradeType(e.target.value)}
              disabled={!isBankOfCorda}
            >
              {isBankOfCorda && (
                <>
                  <option value="issuance">Issuance</option>
                  <option value="redeem">Redeem</option>
                </>
              )}
              <option value="trade">Trade</option>
            </select>
          </div>
          <div className="form-group">
            <label>Securities:</label>
            <select
              value={securities}
              onChange={(e) => setSecurities(e.target.value)}
            >
              <option value="CommercialPaper">Commercial Paper</option>
              <option value="Cash">Cash</option>
            </select>
          </div>
          <div className="form-group">
            <label>Amount:</label>
            <input
              type="text"
              placeholder="Enter amount"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
              required
              className="amount-input"
            />
          </div>
          <div className="form-group">
            <label>Currency:</label>
            <select
              value={currency}
              onChange={(e) => setCurrency(e.target.value)}
              required
            >
              <option value="USD">USD</option>
              <option value="EUR">EUR</option>
              <option value="GBP">GBP</option>
              <option value="JPY">JPY</option>
            </select>
          </div>
          <div className="form-group">
            <label>Unit:</label>
            <input
              type="text"
              placeholder="Enter unit"
              value={unit}
              onChange={(e) => setUnit(e.target.value)}
              required
              className="unit-input"
            />
          </div>
          {/* For issuance and redeem, use issuer/recipient labels and restrict issuer to BankOfCorda */}
          {(tradeType === 'issuance' || tradeType === 'redeem') ? (
            <>
              <div className="form-group">
                <label>Issuer:</label>
                <select
                  value={buyerName}
                  onChange={handleBuyerChange}
                  required
                  disabled={true} // BankOfCorda is fixed as issuer
                >
                  <option value={selfNode}>{selfNode}</option>
                </select>
              </div>
              <div className="form-group">
                <label>Recipient:</label>
                <select
                  value={sellerName}
                  onChange={(e) => {
                    const newRecipient = e.target.value
                    setSellerName(newRecipient)
                    // For issuance/redeem, issuer is always self (BankOfCorda)
                    setBuyerName(selfNode)
                  }}
                  required
                >
                  {nodes.map((node, index) => (
                    // Exclude self node from recipient options for redeem
                    tradeType === 'redeem' && node === selfNode ? null : (
                      <option key={index} value={node}>{node}</option>
                    )
                  ))}
                </select>
              </div>
            </>
          ) : (
            // For regular trade, use buyer/seller labels
            <>
              <div className="form-group">
                <label>Buyer Name:</label>
                <select
                  value={buyerName}
                  onChange={handleBuyerChange}
                  required
                >
                  {nodes.map((node, index) => (
                    <option key={index} value={node}>{node}</option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label>Seller Name:</label>
                <select
                  value={sellerName}
                  onChange={handleSellerChange}
                  required
                >
                  {nodes.map((node, index) => (
                    <option key={index} value={node}>{node}</option>
                  ))}
                </select>
              </div>
            </>
          )}
          {/* Error message for same buyer/seller */}
          {buyerName === sellerName && (
            <div className="error-message">
              {tradeType === 'issuance' || tradeType === 'redeem' ? (
                <p>Issuer and recipient cannot be the same</p>
              ) : (
                <p>Buyer and seller cannot be the same</p>
              )}
            </div>
          )}
        <button type="submit" disabled={loading || buyerName === sellerName}>
          {loading ? 'Processing...' : 
            tradeType === 'issuance' ? 'Create Issuance' : 
            tradeType === 'redeem' ? 'Redeem Security' : 'Create Trade'
          }
        </button>
        </form>
      )}
    </div>
  )
}

export default CreateTradeForm