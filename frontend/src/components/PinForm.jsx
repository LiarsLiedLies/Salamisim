import { useState } from 'react'
import { api, uploadPhoto } from '../api'

const CURRENT_YEAR = new Date().getFullYear()

// form for a new memory, either at an existing place (location) or at a new clicked spot (spot)
function PinForm({ location, spot, onSaved, onCancel }) {
  const [placeName, setPlaceName] = useState('')
  const [province, setProvince] = useState('')
  const [title, setTitle] = useState('')
  const [story, setStory] = useState('')
  const [year, setYear] = useState('')
  const [photo, setPhoto] = useState(null)
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')

    // same checks as the backend so the user sees the problem before sending
    const yearOfMemory = year === '' ? null : Number(year)
    if (title.trim() === '' || story.trim() === '') {
      setError('Title and story cannot be empty')
      return
    }
    if (yearOfMemory !== null && (yearOfMemory < 1800 || yearOfMemory > CURRENT_YEAR)) {
      setError('Year must be between 1800 and ' + CURRENT_YEAR)
      return
    }

    setSaving(true)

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

      // the memory is saved first because the photo needs its id
      if (photo) {
        try {
          saved = await uploadPhoto(saved.id, photo)
        } catch (err) {
          alert('Your memory was saved but the photo was not: ' + err.message)
        }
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
      <p className="muted">Share a personal story. Ads and promotional posts are not allowed.</p>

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
      <input type="number" min="1800" max={CURRENT_YEAR} value={year} onChange={(e) => setYear(e.target.value)} placeholder="e.g. 1998" />

      <label>Your story</label>
      <textarea rows="8" value={story} onChange={(e) => setStory(e.target.value)} required />

      <label>Old photo (optional, JPG/PNG/WEBP, max 5 MB)</label>
      <input type="file" accept="image/jpeg,image/png,image/webp"
             onChange={(e) => setPhoto(e.target.files[0] || null)} />

      {error && <p className="error">{error}</p>}

      <div className="form-buttons">
        <button type="submit" disabled={saving}>{saving ? 'Saving...' : 'Save memory'}</button>
        <button type="button" onClick={onCancel}>Cancel</button>
      </div>
    </form>
  )
}

export default PinForm
