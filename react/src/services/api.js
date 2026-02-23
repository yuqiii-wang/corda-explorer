const API_BASE_URL = 'http://localhost:8081/api'

// Fetch data from the API
async function fetchData(endpoint, options = {}) {
  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    headers: {
      'Content-Type': 'application/json',
      ...options.headers
    },
    ...options
  })

  if (!response.ok) {
    const errorData = await response.text()
    throw new Error(errorData || 'API request failed')
  }

  // Check if response is JSON
  const contentType = response.headers.get('content-type')
  if (contentType && contentType.includes('application/json')) {
    return response.json()
  }

  return response.text()
}

// API methods
export const api = {
  // Auth methods
  login: async (credentials) => {
    return fetchData('/login', {
      method: 'POST',
      body: JSON.stringify(credentials)
    })
  },

  // Node methods
  getNodeInfo: async () => {
    return fetchData('/me')
  },

  getTransactions: async () => {
    return fetchData('/transactions')
  },

  getStates: async () => {
    return fetchData('/states')
  },

  getCashPositions: async () => {
    return fetchData('/cash')
  },

  getSecuritiesPositions: async () => {
    return fetchData('/securities')
  },

  getNodes: async () => {
    return fetchData('/nodes')
  },

  selectIdentity: async (propertiesPath) => {
    return fetchData('/select-identity', {
      method: 'POST',
      body: JSON.stringify(propertiesPath)
    })
  },

  // Trade methods
  createTrade: async (tradeData) => {
    return fetchData('/create-trade', {
      method: 'POST',
      body: JSON.stringify(tradeData)
    })
  },

  acknowledgeTrade: async (ackData) => {
    return fetchData('/acknowledge-trade', {
      method: 'POST',
      body: JSON.stringify(ackData)
    })
  },

  getTradeDetails: async (tradeId) => {
    return fetchData(`/trade-details/${tradeId}`)
  },

  getAllTradeDetails: async () => {
    return fetchData('/trade-details')
  }
}

export default api