import { useEffect, useState } from 'react'
import { api } from '../api'
import MemoryList from '../components/MemoryList'

function ProfilePage({ user, onUserChange, savedMemories, onToggleSave, onOpenMemory }) {
  const [username, setUsername] = useState(user.username)
  const [message, setMessage] = useState('')
  const [myMemories, setMyMemories] = useState([])

  useEffect(() => {
    api('/api/memories/mine').then(setMyMemories).catch(() => setMyMemories([]))
  }, [])

  async function handleSave(e) {
    e.preventDefault()
    if (username.trim() === '') {
      setMessage('Username cannot be empty')
      return
    }
    try {
      const updated = await api('/api/users/me/username', {
        method: 'PUT',
        body: JSON.stringify({ username }),
      })
      onUserChange(updated)
      setMessage('Username updated')
    } catch (err) {
      setMessage(err.message)
    }
  }

  return (
    <div className="page">
      <h1>My Profile</h1>

      <section className="card">
        <form onSubmit={handleSave} className="profile-form">
          <label>Username</label>
          <input value={username} onChange={(e) => setUsername(e.target.value)} />
          <button type="submit">Save</button>
        </form>
        {message && <p className="muted">{message}</p>}
        <p className="muted">Email: {user.email}</p>
        <p className="muted">Joined: {new Date(user.createdAt).toLocaleDateString()}</p>
        <p className="muted">{myMemories.length} memories pinned · {savedMemories.length} saved</p>
      </section>

      <div className="dashboard-grid">
        <section className="card">
          <h2>My contributions</h2>
          <MemoryList memories={myMemories} onSelect={onOpenMemory}
                      emptyText="You haven't pinned any memories yet." />
        </section>

        <section className="card">
          <h2>Saved pins</h2>
          {savedMemories.length === 0 ? (
            <p className="muted">No saved pins yet.</p>
          ) : (
            <ul className="memory-list">
              {savedMemories.map((m) => (
                <li key={m.id} className="with-button">
                  <span onClick={() => onOpenMemory(m)}>
                    <strong>{m.title}</strong>
                    <span className="muted"> · {m.location.placeName}</span>
                  </span>
                  <button className="small-button" onClick={() => onToggleSave(m)}>Remove</button>
                </li>
              ))}
            </ul>
          )}
        </section>
      </div>
    </div>
  )
}

export default ProfilePage
