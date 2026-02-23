import { useState, useEffect } from 'react'
import { api } from '../services/api'

function AcknowledgeTradeForm({ onSubmit, loading, transactions, selfNode }) {
  const [tradeId, setTradeId] = useState('')
  const [acceptTrade, setAcceptTrade] = useState(true)
  const [selectedTrade, setSelectedTrade] = useState(null)
  const [tradeDetails, setTradeDetails] = useState([])
  const [loadingTradeDetails, setLoadingTradeDetails] = useState(false)

  // Fetch all trade details when component mounts
  useEffect(() => {
    const fetchTradeDetails = async () => {
      setLoadingTradeDetails(true)
      try {
        const details = await api.getAllTradeDetails()
        setTradeDetails(details)
      } catch (error) {
        console.error('Error fetching trade details:', error)
      } finally {
        setLoadingTradeDetails(false)
      }
    }

    fetchTradeDetails()
  }, [])

  const handleTradeIdChange = async (e) => {
    const newTradeId = e.target.value
    setTradeId(newTradeId)
    
    // Find the selected trade details
    if (newTradeId) {
      // First check our fetched trade details
      const fetchedTrade = tradeDetails.find(trade => trade.id === newTradeId)
      if (fetchedTrade) {
        setSelectedTrade(fetchedTrade)
      } else {
        // Try to fetch details for this specific trade ID
        try {
          const details = await api.getTradeDetails(newTradeId)
          if (details) {
            setSelectedTrade(details)
          } else {
            // For real transaction IDs, create a basic trade object
            setSelectedTrade({
              id: newTradeId,
              type: 'trade',
              amount: '0',
              currency: 'USD',
              securities: 'Unknown',
              unit: '1',
              buyer: 'Unknown',
              seller: 'Unknown'
            })
          }
        } catch (error) {
          console.error('Error fetching trade details:', error)
          // If fetch fails, create a basic trade object
          setSelectedTrade({
            id: newTradeId,
            type: 'trade',
            amount: '0',
            currency: 'USD',
            securities: 'Unknown',
            unit: '1',
            buyer: 'Unknown',
            seller: 'Unknown'
          })
        }
      }
    } else {
      setSelectedTrade(null)
    }
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    await onSubmit({ tradeId, accept: acceptTrade })
  }

  return (
    <div className="card">
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label>Trade ID:</label>
          <select
            value={tradeId}
            onChange={handleTradeIdChange}
            required
            disabled={loadingTradeDetails}
          >
            <option value="">Select Trade ID</option>
            {/* Add fetched trade details with detailed labels */}
            {tradeDetails.map((trade, index) => (
              <option key={index} value={trade.id}>
                {trade.id} - {trade.buyer} → {trade.seller} | {trade.securities} | {trade.amount} {trade.currency}
              </option>
            ))}
            {/* Add real blockchain transactions */}
            {transactions.map((tx, index) => (
              <option key={index} value={tx}>{tx}</option>
            ))}
          </select>
          {loadingTradeDetails && <div className="loading-indicator">Loading trade details...</div>}
        </div>
        
        {selectedTrade && (
          <div className="form-group trade-details">
            <label>Trade Details:</label>
            <div className="trade-details-content">
              <p><strong>Type:</strong> {selectedTrade.type}</p>
              <p><strong>Amount:</strong> {selectedTrade.amount} {selectedTrade.currency}</p>
              <p><strong>Securities:</strong> {selectedTrade.securities}</p>
              <p><strong>Unit:</strong> {selectedTrade.unit}</p>
              <p><strong>Buyer:</strong> {selectedTrade.buyer}</p>
              <p><strong>Seller:</strong> {selectedTrade.seller}</p>
            </div>
          </div>
        )}
        
        <div className="form-group">
          <label>Action:</label>
          <div className="radio-group">
            <label>
              <input
                type="radio"
                name="action"
                value="accept"
                checked={acceptTrade}
                onChange={() => setAcceptTrade(true)}
              />
              Accept
            </label>
            <label>
              <input
                type="radio"
                name="action"
                value="reject"
                checked={!acceptTrade}
                onChange={() => setAcceptTrade(false)}
              />
              Reject
            </label>
          </div>
        </div>
        <button type="submit" disabled={loading}>
          {loading ? 'Processing...' : 'Submit Acknowledgment'}
        </button>
      </form>
    </div>
  )
}

export default AcknowledgeTradeForm