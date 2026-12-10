import { useEffect, useState } from 'react'
import { MapContainer, TileLayer, Marker, Popup, CircleMarker, useMap, useMapEvents } from 'react-leaflet'
import { api } from '../api'
import PinForm from '../components/PinForm'
import MemoryDetail from '../components/MemoryDetail'
import MemoryList from '../components/MemoryList'

// center of the philippines and a box around it so the map cant scroll away
const PH_CENTER = [12.88, 121.77]
const PH_BOUNDS = [[4.5, 116.0], [21.5, 127.0]]
const NEARBY_KM = 5

// listens for clicks on the map
function ClickHandler({ onClick }) {
  useMapEvents({
    click(e) {
      onClick(e.latlng)
    },
  })
  return null
}

// moves the map when the gps position is found or a memory is opened from another page
function FlyTo({ position }) {
  const map = useMap()
  useEffect(() => {
    if (position) map.flyTo(position, 15)
  }, [position, map])
  return null
}

// memories come back one by one, this groups them by place so each place gets one marker
function groupByLocation(memories) {
  const groups = {}
  for (const memory of memories) {
    const id = memory.location.id
    if (!groups[id]) groups[id] = { location: memory.location, memories: [] }
    groups[id].memories.push(memory)
  }
  return Object.values(groups)
}

function MapPage({ user, focusMemory, savedIds, onToggleSave, onMemoryDeleted }) {
  const [memories, setMemories] = useState([])
  const [newSpot, setNewSpot] = useState(null)
  const [addToLocation, setAddToLocation] = useState(null)
  const [selected, setSelected] = useState(focusMemory)
  const [myPosition, setMyPosition] = useState(null)
  const [flyTarget, setFlyTarget] = useState(
    focusMemory ? [focusMemory.location.latitude, focusMemory.location.longitude] : null,
  )
  const [nearby, setNearby] = useState([])
  const [message, setMessage] = useState('')

  useEffect(() => {
    api('/api/memories').then(setMemories).catch((err) => setMessage(err.message))
  }, [])

  function handleMapClick(latlng) {
    setSelected(null)
    setAddToLocation(null)
    setNewSpot(latlng)
  }

  function startAddAt(location) {
    setSelected(null)
    setNewSpot(null)
    setAddToLocation(location)
  }

  function closeForm() {
    setNewSpot(null)
    setAddToLocation(null)
  }

  function handleSaved(memory) {
    setMemories([memory, ...memories])
    closeForm()
    setSelected(memory)
  }

  // after adding or deleting a photo the backend sends back the updated memory
  function handleMemoryChange(updated) {
    setMemories(memories.map((m) => (m.id === updated.id ? updated : m)))
    setNearby(nearby.map((m) => (m.id === updated.id ? updated : m)))
    setSelected(updated)
  }

  function handleDeleted(id) {
    setMemories(memories.filter((m) => m.id !== id))
    setNearby(nearby.filter((m) => m.id !== id))
    setSelected(null)
    onMemoryDeleted(id)
  }

  function findMe() {
    if (!navigator.geolocation) {
      setMessage('Your browser does not support GPS location')
      return
    }
    setMessage('Finding your location...')
    navigator.geolocation.getCurrentPosition(
      async (pos) => {
        const lat = pos.coords.latitude
        const lng = pos.coords.longitude
        setMyPosition([lat, lng])
        setFlyTarget([lat, lng])
        try {
          const list = await api(`/api/memories/nearby?lat=${lat}&lng=${lng}&radiusKm=${NEARBY_KM}`)
          setNearby(list)
          setMessage(list.length === 0 ? 'No memories near you yet. Be the first to pin one!' : '')
        } catch (err) {
          setMessage(err.message)
        }
      },
      () => setMessage('Could not get your location. Please allow location access.'),
    )
  }

  // what to show in the side panel
  let panel
  if (newSpot || addToLocation) {
    panel = <PinForm location={addToLocation} spot={newSpot} onSaved={handleSaved} onCancel={closeForm} />
  } else if (selected) {
    panel = <MemoryDetail memory={selected} currentUser={user}
                          isSaved={savedIds.has(selected.id)} onToggleSave={onToggleSave}
                          onClose={() => setSelected(null)} onDeleted={handleDeleted}
                          onMemoryChange={handleMemoryChange} />
  } else {
    panel = (
      <div>
        <h2>Story Map</h2>
        <p className="muted">Click anywhere on the map to pin a memory, or click a marker to read the stories there.</p>
        <button onClick={findMe}>Use my location</button>
        {message && <p className="muted">{message}</p>}
        {nearby.length > 0 && (
          <>
            <h3>Memories near you</h3>
            <MemoryList memories={nearby} onSelect={setSelected} emptyText="" />
          </>
        )}
      </div>
    )
  }

  return (
    <div className="map-page">
      <MapContainer center={PH_CENTER} zoom={6} minZoom={5} maxBounds={PH_BOUNDS} className="map">
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />
        <ClickHandler onClick={handleMapClick} />
        <FlyTo position={flyTarget} />

        {groupByLocation(memories).map((group) => (
          <Marker key={group.location.id} position={[group.location.latitude, group.location.longitude]}>
            <Popup>
              <strong>{group.location.placeName}</strong>
              <ul className="popup-list">
                {group.memories.map((m) => (
                  <li key={m.id}>
                    <button className="link-button" onClick={() => setSelected(m)}>{m.title}</button>
                  </li>
                ))}
              </ul>
              <button onClick={() => startAddAt(group.location)}>Add a memory here</button>
            </Popup>
          </Marker>
        ))}

        {newSpot && <CircleMarker center={newSpot} radius={10} pathOptions={{ color: '#8b5e3c' }} />}
        {myPosition && <CircleMarker center={myPosition} radius={8} pathOptions={{ color: '#1e66f5' }} />}
      </MapContainer>

      <aside className="side-panel">{panel}</aside>
    </div>
  )
}

export default MapPage
