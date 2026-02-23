import { useState } from 'react'

function LoginForm({ onLogin, loading }) {
  const [host, setHost] = useState('localhost')
  const [port, setPort] = useState(10009)
  const [username, setUsername] = useState('demo')
  const [password, setPassword] = useState('demo')

  const handleSubmit = async (e) => {
    e.preventDefault()
    await onLogin({ host, port, username, password })
  }

  return (
    <div className="login-form-container">
      <h2>Login</h2>
      <form onSubmit={handleSubmit} className="login-form">
        <div className="form-row">
          <div className="form-group">
            <label>Host:</label>
            <input
              type="text"
              placeholder="Enter host"
              value={host}
              onChange={(e) => setHost(e.target.value)}
              required
            />
          </div>
          <div className="form-group">
            <label>Port:</label>
            <input
              type="number"
              placeholder="Enter port"
              value={port}
              onChange={(e) => setPort(parseInt(e.target.value))}
              required
            />
          </div>
        </div>
        <div className="form-row">
          <div className="form-group">
            <label>Username:</label>
            <input
              type="text"
              placeholder="Enter username"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              required
            />
          </div>
          <div className="form-group">
            <label>Password:</label>
            <input
              type="password"
              placeholder="Enter password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </div>
        </div>
        <button type="submit" disabled={loading} className="login-btn">
          {loading ? 'Logging in...' : 'Login'}
        </button>
      </form>
    </div>
  )
}

export default LoginForm