import { useEffect, useState } from 'react'
import { api } from './api'
import LoginPage from './pages/LoginPage'

function App() {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  // check if there is already a session when the page loads
  useEffect(() => {
    api('/api/auth/me')
      .then(setUser)
      .catch(() => setUser(null))
      .finally(() => setLoading(false))
  }, [])

  async function handleLogout() {
    await api('/api/auth/logout', { method: 'POST' })
    setUser(null)
  }

  if (loading) return <p className="center">Loading...</p>

  if (!user) return <LoginPage onLogin={setUser} />

  return (
    <div>
      <header className="navbar">
        <span className="logo">Salamisim</span>
        <span>Hi, {user.username}</span>
        <button onClick={handleLogout}>Logout</button>
      </header>
      <main className="content">
        <p>You are logged in. The map will go here.</p>
      </main>
    </div>
  )
}

export default App
