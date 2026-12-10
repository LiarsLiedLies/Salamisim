import { useEffect, useState } from 'react'
import { api } from '../api'
import MemoryList from '../components/MemoryList'

const NEARBY_KM = 5

function DashboardPage({ user, savedMemories, onOpenMemory }) {
  const [myMemories, setMyMemories] = useState([])
  const [recent, setRecent] = useState([])
  const [nearby, setNearby] = useState(null)
  const [nearbyMessage, setNearbyMessage] = useState('')

  useEffect(() => {
    api('/api/memories/mine').then(setMyMemories).catch(() => setMyMemories([]))
    api('/api/memories/recent').then(setRecent).catch(() => setRecent([]))
  }, [])

  function loadNearby() {
    if (!navigator.geolocation) {
      setNearbyMessage('Your browser does not support GPS location')
      return
    }
    setNearbyMessage('Finding your location...')
    navigator.geolocation.getCurrentPosition(
      async (pos) => {
        try {
          const { latitude, longitude } = pos.coords
          const list = await api(`/api/memories/nearby?lat=${latitude}&lng=${longitude}&radiusKm=${NEARBY_KM}`)
          setNearby(list)
          setNearbyMessage('')
        } catch (err) {
          setNearbyMessage(err.message)
        }
      },
      () => setNearbyMessage('Could not get your location. Please allow location access.'),
    )
  }

  return (
    <div className="page">
      <h1>Welcome back, {user.username}!</h1>

      <div className="dashboard-grid">
        <section className="card">
          <h2>Memories near you</h2>
          {nearby === null ? (
            <button onClick={loadNearby}>Use my location</button>
          ) : (
            <MemoryList memories={nearby} onSelect={onOpenMemory}
                        emptyText={`No memories within ${NEARBY_KM} km yet.`} />
          )}
          {nearbyMessage && <p className="muted">{nearbyMessage}</p>}
        </section>

        <section className="card">
          <h2>My pinned stories</h2>
          <MemoryList memories={myMemories.slice(0, 5)} onSelect={onOpenMemory}
                      emptyText="You haven't pinned any memories yet. Go to the map to add one." />
        </section>

        <section className="card">
          <h2>Saved pins</h2>
          <MemoryList memories={savedMemories.slice(0, 5)} onSelect={onOpenMemory}
                      emptyText="Memories you save will show up here." />
        </section>

        <section className="card">
          <h2>Recently pinned</h2>
          <MemoryList memories={recent} onSelect={onOpenMemory} emptyText="No memories yet." />
        </section>
      </div>
    </div>
  )
}

export default DashboardPage
