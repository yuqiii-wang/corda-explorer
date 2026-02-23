import { useState, useEffect } from 'react'
import './App.css'
import LoginForm from './components/LoginForm'
import CreateTradeForm from './components/CreateTradeForm'
import AcknowledgeTradeForm from './components/AcknowledgeTradeForm'
import DataDisplay from './components/DataDisplay'
import { api } from './services/api'
import { parseState } from './utils/stateUtils'

function App() {
  const [nodeInfo, setNodeInfo] = useState('')
  const [transactions, setTransactions] = useState([])
  const [states, setStates] = useState([])
  const [cashPositions, setCashPositions] = useState([])
  const [securitiesPositions, setSecuritiesPositions] = useState([])
  const [nodes, setNodes] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [isLoggedIn, setIsLoggedIn] = useState(false)
  const [tradeMessage, setTradeMessage] = useState('')
  const [ackMessage, setAckMessage] = useState('')
  const [showTransactions, setShowTransactions] = useState(true)
  const [showStates, setShowStates] = useState(true)
  const [showCashPositions, setShowCashPositions] = useState(true)
  const [showSecuritiesPositions, setShowSecuritiesPositions] = useState(true)
  const [isSettingsOpen, setIsSettingsOpen] = useState(false)

  // Fetch data from the API
  const fetchData = async () => {
    console.log('Starting fetchData...')
    setLoading(true)
    setError('')
    try {
      // Fetch node info
      console.log('Fetching node info...')
      const nodeInfoData = await api.getNodeInfo()
      console.log('Node info:', nodeInfoData)
      setNodeInfo(nodeInfoData)
      setIsLoggedIn(true)

      // Fetch transactions
      console.log('Fetching transactions...')
      const transactionsData = await api.getTransactions()
      console.log('Transactions:', transactionsData.length)
      setTransactions(transactionsData)

      // Fetch states
      console.log('Fetching states...')
      const statesData = await api.getStates()
      console.log('States:', statesData.length)
      setStates(statesData)

      // Fetch cash positions
      console.log('Fetching cash positions...')
      const cashData = await api.getCashPositions()
      console.log('Cash positions:', cashData.length, cashData)
      setCashPositions(cashData)

      // Fetch securities positions
      console.log('Fetching securities positions...')
      const securitiesData = await api.getSecuritiesPositions()
      console.log('Securities positions:', securitiesData.length, securitiesData)
      setSecuritiesPositions(securitiesData)

      // Fetch nodes
      console.log('Fetching nodes...')
      const nodesData = await api.getNodes()
      console.log('Nodes:', nodesData.length)
      // Filter out notary nodes (nodes containing 'Notary' in their name)
      const filteredNodes = nodesData.filter(node => !node.includes('Notary'))
      setNodes(filteredNodes)
    } catch (err) {
      console.error('Error fetching data:', err)
      setError('Error fetching data: ' + err.message)
      setIsLoggedIn(false)
    } finally {
      setLoading(false)
      console.log('FetchData completed')
    }
  }

  // Handle login
  const handleLogin = async (credentials) => {
    setLoading(true)
    setError('')
    try {
      const data = await api.login(credentials)
      setNodeInfo(data)
      setIsLoggedIn(true)
      // Fetch data after login
      await fetchData()
    } catch (err) {
      setError('Login failed: ' + err.message)
    } finally {
      setLoading(false)
    }
  }

  // Handle logout
  const handleLogout = () => {
    setNodeInfo('')
    setIsLoggedIn(false)
    setTransactions([])
    setStates([])
    setCashPositions([])
    setSecuritiesPositions([])
    setNodes([])
  }

  // Handle trade creation
  const handleCreateTrade = async (tradeData) => {
    console.log('Sending trade data:', tradeData);
    setLoading(true)
    setError('')
    setTradeMessage('')
    try {
      const data = await api.createTrade(tradeData)
      console.log('Received response:', data);
      setTradeMessage(data)
      // Refresh data to see new transaction
      await fetchData()
    } catch (err) {
      console.error('Error creating trade:', err);
      setError('Trade creation failed: ' + err.message)
    } finally {
      setLoading(false)
    }
  }

  // Handle trade acknowledgment
  const handleAcknowledgeTrade = async (ackData) => {
    setLoading(true)
    setError('')
    setAckMessage('')
    try {
      const data = await api.acknowledgeTrade(ackData)
      const timestamp = new Date().toLocaleString()
      setAckMessage(`${data} (${timestamp})`)
      // Refresh data to see updated transaction
      await fetchData()
    } catch (err) {
      setError('Trade acknowledgment failed: ' + err.message)
    } finally {
      setLoading(false)
    }
  }

  // Fetch data on component mount
  useEffect(() => {
    console.log('Component mounted, calling fetchData...')
    fetchData()
  }, [])

  // Debug: Log state changes
  useEffect(() => {
    console.log('Cash positions updated:', cashPositions.length)
  }, [cashPositions])

  useEffect(() => {
    console.log('Securities positions updated:', securitiesPositions.length)
  }, [securitiesPositions])

  useEffect(() => {
    console.log('Is logged in:', isLoggedIn)
  }, [isLoggedIn])

  return (
    <div className="app">
      <header className="app-header">
        <h1>Corda Blockchain Explorer</h1>
        {isLoggedIn ? (
          <div className="user-info">
            <span className="node-info">{nodeInfo}</span>
            <button 
              onClick={fetchData} 
              disabled={loading} 
              className="refresh-btn-header"
              title="Refresh Data"
            >
              ↻
            </button>
            <button className="logout-btn" onClick={handleLogout}>
              Logout
            </button>
            <div className="settings-container">
              <button 
                className="settings-btn"
                onClick={() => setIsSettingsOpen(!isSettingsOpen)}
                title="Settings"
              >
                ☰
              </button>
              {isSettingsOpen && (
                <div className="settings-dropdown">
                  <div 
                    className="settings-item"
                    onClick={() => setShowTransactions(!showTransactions)}
                  >
                    <span className="settings-item-checkbox">
                      {showTransactions ? '✓' : ''}
                    </span>
                    <span className="settings-item-label">Transactions</span>
                  </div>
                  <div 
                    className="settings-item"
                    onClick={() => setShowStates(!showStates)}
                  >
                    <span className="settings-item-checkbox">
                      {showStates ? '✓' : ''}
                    </span>
                    <span className="settings-item-label">States</span>
                  </div>
                  <div 
                    className="settings-item"
                    onClick={() => setShowCashPositions(!showCashPositions)}
                  >
                    <span className="settings-item-checkbox">
                      {showCashPositions ? '✓' : ''}
                    </span>
                    <span className="settings-item-label">Cash Positions</span>
                  </div>
                  <div 
                    className="settings-item"
                    onClick={() => setShowSecuritiesPositions(!showSecuritiesPositions)}
                  >
                    <span className="settings-item-checkbox">
                      {showSecuritiesPositions ? '✓' : ''}
                    </span>
                    <span className="settings-item-label">Securities Positions</span>
                  </div>
                </div>
              )}
            </div>
          </div>
        ) : (
          <LoginForm onLogin={handleLogin} loading={loading} />
        )}
      </header>
      
      {error && (
        <div className="error-message">
          <span className="message-text">{error}</span>
          <button className="close-btn" onClick={() => setError('')}>×</button>
        </div>
      )}
      {tradeMessage && (
        <div className="success-message">
          <span className="message-text">{tradeMessage}</span>
          <button className="close-btn" onClick={() => setTradeMessage('')}>×</button>
        </div>
      )}
      {ackMessage && (
        <div className="success-message">
          <span className="message-text">{ackMessage}</span>
          <button className="close-btn" onClick={() => setAckMessage('')}>×</button>
        </div>
      )}
      
      {isLoggedIn && (
        <div className="main-content">
          {/* Node Info */}
          <DataDisplay 
            nodeInfo={nodeInfo} 
            title="Node Info" 
            data="nodeInfo" 
          />

          {/* Node Asset Position */}
          <div className="section">
            <h2>Node Asset Position</h2>
            <div className="card">
              {/* Cash Positions */}
              <div className="asset-section">
                <h3>Cash</h3>
                {Array.isArray(cashPositions) && cashPositions.length > 0 ? (
                  <div className="asset-items">
                    {cashPositions.map((cash, index) => {
                      const parsedCash = parseState(cash);
                      return (
                        <div key={index} className="asset-item">
                          <div className="asset-field">
                            <span className="asset-field-label">Quantity:</span>
                            <span className="asset-field-value">{parsedCash.fields.amount || 'N/A'}</span>
                          </div>
                          <div className="asset-field">
                            <span className="asset-field-label">Item:</span>
                            <span className="asset-field-value">Cash</span>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                ) : (
                  <p>No cash positions available</p>
                )}
              </div>
              
              {/* Securities Positions */}
              <div className="asset-section">
                <h3>Securities</h3>
                {Array.isArray(securitiesPositions) && securitiesPositions.length > 0 ? (
                  <div className="asset-items">
                    {securitiesPositions.map((security, index) => {
                      const parsedSecurity = parseState(security);
                      return (
                        <div key={index} className="asset-item">
                          <div className="asset-field">
                            <span className="asset-field-label">Quantity:</span>
                            <span className="asset-field-value">{parsedSecurity.fields.faceValue || parsedSecurity.fields.amount || 'N/A'}</span>
                          </div>
                          <div className="asset-field">
                            <span className="asset-field-label">Item:</span>
                            <span className="asset-field-value">{parsedSecurity.fields.issuance || 'Securities'}</span>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                ) : (
                  <p>No securities positions available</p>
                )}
              </div>
            </div>
          </div>

          {/* Create Trade */}
          <div className="section">
            <h2>Create Trade</h2>
            <CreateTradeForm 
              onSubmit={handleCreateTrade} 
              loading={loading} 
              nodes={nodes}
              selfNode={nodeInfo}
            />
          </div>

          {/* Acknowledge Trade */}
          <div className="section">
            <h2>Acknowledge Trade</h2>
            <AcknowledgeTradeForm 
              onSubmit={handleAcknowledgeTrade} 
              loading={loading} 
              transactions={transactions} 
              selfNode={nodeInfo}
            />
          </div>

          {/* Transactions */}
          {showTransactions && (
            <DataDisplay 
              transactions={transactions} 
              title="Transactions" 
              data="transactions" 
            />
          )}

          {/* States */}
          {showStates && (
            <DataDisplay 
              states={states} 
              title="States" 
              data="states" 
            />
          )}
        </div>
      )}
    </div>
  )
}

export default App