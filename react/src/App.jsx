import { useState, useEffect } from 'react'
import './App.css'

function App() {
  const [nodeInfo, setNodeInfo] = useState('')
  const [transactions, setTransactions] = useState([])
  const [states, setStates] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const fetchData = async () => {
    setLoading(true)
    setError('')
    try {
      // Fetch node info
      const nodeInfoResponse = await fetch('http://localhost:8080/api/me')
      if (nodeInfoResponse.ok) {
        const nodeInfoData = await nodeInfoResponse.text()
        setNodeInfo(nodeInfoData)
      }

      // Fetch transactions
      const transactionsResponse = await fetch('http://localhost:8080/api/transactions')
      if (transactionsResponse.ok) {
        const transactionsData = await transactionsResponse.json()
        setTransactions(transactionsData)
      }

      // Fetch states
      const statesResponse = await fetch('http://localhost:8080/api/states')
      if (statesResponse.ok) {
        const statesData = await statesResponse.json()
        setStates(statesData)
      }
    } catch (err) {
      setError('Error fetching data: ' + err.message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchData()
  }, [])

  return (
    <div className="app">
      <h1>Corda Blockchain Explorer</h1>
      
      {error && <div className="error">{error}</div>}
      
      <button onClick={fetchData} disabled={loading}>
        {loading ? 'Loading...' : 'Refresh Data'}
      </button>

      <div className="section">
        <h2>Node Info</h2>
        <div className="card">
          <p>{nodeInfo || 'No node information available'}</p>
        </div>
      </div>

      <div className="section">
        <h2>Transactions</h2>
        <div className="card">
          {transactions.length > 0 ? (
            <ul>
              {transactions.map((tx, index) => (
                <li key={index}>{tx}</li>
              ))}
            </ul>
          ) : (
            <p>No transactions available</p>
          )}
        </div>
      </div>

      <div className="section">
        <h2>States</h2>
        <div className="card">
          {states.length > 0 ? (
            <ul>
              {states.map((state, index) => (
                <li key={index}>{state}</li>
              ))}
            </ul>
          ) : (
            <p>No states available</p>
          )}
        </div>
      </div>
    </div>
  )
}

export default App
