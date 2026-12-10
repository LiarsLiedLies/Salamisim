import { useState } from 'react'
import { api } from '../api'

// form for a new memory, either at an existing place (location) or at a new clicked spot (spot)
function PinForm({ location, spot, onSaved, onCancel }) {
  const [placeName, setPlaceName] = useState('')
  const [province, setProvince] = useState('')
  const [title, setTitle] = useState('')
  const [story, setStory] = useState('')
  const [year, setYear] = useState('')
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setSaving(true)

    const yearOfMemory = year === '' ? null : Number(year)

    try {
      let saved
      if (location) {
        saved = await api('/api/memories', {
          method: 'POST',
          body: JSON.stringify({ title, story, yearOfMemory, locationId: location.id }),
        })
      } else {
        saved = await api('/api/memories/pin', {
          method: 'POST',
          body: JSON.stringify({
            placeName, province, latitude: spot.lat, longitude: spot.lng,
            title, story, yearOfMemory,
          }),
        })
      }
      onSaved(saved)
    } catch (err) {
      setError(err.message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <form className="pin-form" onSubmit={handleSubmit}>
      <h2>Pin a memory</h2>

      {location ? (
        <p className="muted">At {location.placeName}{location.province && ', ' + location.province}</p>
      ) : (
        <>
          <label>Place name</label>
          <input value={placeName} onChange={(e) => setPlaceName(e.target.value)}
                 placeholder="e.g. Colon Street, old sari-sari store" required />
          <label>Province</label>
          <input value={province} onChange={(e) => setProvince(e.target.value)} placeholder="e.g. Cebu" />
        </>
      )}

      <label>Title</label>
      <input value={title} onChange={(e) => setTitle(e.target.value)} required />

      <label>Year (optional)</label>
      <input type="number" value={year} onChange={(e) => setYear(e.target.value)} placeholder="e.g. 1998" />

      <label>Your story</label>
      <textarea rows="8" value={story} onChange={(e) => setStory(e.target.value)} required />

      {error && <p className="error">{error}</p>}

      <div className="form-buttons">
        <button type="submit" disabled={saving}>{saving ? 'Saving...' : 'Save memory'}</button>
        <button type="button" onClick={onCancel}>Cancel</button>
      </div>
    </form>
  )
}

export default PinForm
