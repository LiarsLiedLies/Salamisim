import { useEffect, useState } from 'react'
import { api } from './api'
import LoginPage from './pages/LoginPage'
import MapPage from './pages/MapPage'
import DashboardPage from './pages/DashboardPage'
import ProfilePage from './pages/ProfilePage'

function App() {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const [page, setPage] = useState('dashboard')
  const [savedMemories, setSavedMemories] = useState([])
  // memory to open when we switch to the map from the dashboard or profile
  const [focusMemory, setFocusMemory] = useState(null)

  // check if there is already a session when the page loads
  useEffect(() => {
    api('/api/auth/me')
      .then(setUser)
      .catch(() => setUser(null))
      .finally(() => setLoading(false))
  }, [])

  // saved pins are needed on every page so they are loaded here once
  useEffect(() => {
    if (user) {
      api('/api/memories/saved').then(setSavedMemories).catch(() => setSavedMemories([]))
    }
  }, [user?.id])

  const savedIds = new Set(savedMemories.map((m) => m.id))

  async function toggleSave(memory) {
    try {
      if (savedIds.has(memory.id)) {
        await api('/api/memories/' + memory.id + '/save', { method: 'DELETE' })
        setSavedMemories(savedMemories.filter((m) => m.id !== memory.id))
      } else {
        await api('/api/memories/' + memory.id + '/save', { method: 'POST' })
        setSavedMemories([memory, ...savedMemories])
      }
    } catch (err) {
      alert(err.message)
    }
  }

  function openMemory(memory) {
    setFocusMemory(memory)
    setPage('map')
  }

  function goTo(name) {
    setFocusMemory(null)
    setPage(name)
  }

  async function handleLogout() {
    await api('/api/auth/logout', { method: 'POST' })
    setUser(null)
    setSavedMemories([])
    setPage('dashboard')
  }

  if (loading) return <p className="center">Loading...</p>

  if (!user) return <LoginPage onLogin={setUser} />

  return (
    <div>
      <header className="navbar">
        <span className="logo">Salamisim</span>
        <nav>
          <button className={page === 'dashboard' ? 'active' : ''} onClick={() => goTo('dashboard')}>Dashboard</button>
          <button className={page === 'map' ? 'active' : ''} onClick={() => goTo('map')}>Map</button>
          <button className={page === 'profile' ? 'active' : ''} onClick={() => goTo('profile')}>Profile</button>
        </nav>
        <span>Hi, {user.username}</span>
        <button onClick={handleLogout}>Logout</button>
      </header>

      {page === 'dashboard' && (
        <DashboardPage user={user} savedMemories={savedMemories} onOpenMemory={openMemory} />
      )}
      {page === 'map' && (
        // key makes the map reset when a different memory is opened
        <MapPage key={focusMemory ? focusMemory.id : 'map'} user={user} focusMemory={focusMemory}
                 savedIds={savedIds} onToggleSave={toggleSave}
                 onMemoryDeleted={(id) => setSavedMemories(savedMemories.filter((m) => m.id !== id))} />
      )}
      {page === 'profile' && (
        <ProfilePage user={user} onUserChange={setUser} savedMemories={savedMemories}
                     onToggleSave={toggleSave} onOpenMemory={openMemory} />
      )}
    </div>
  )
}

export default App
