import { useState } from 'react'
import { api, fileUrl, uploadPhoto } from '../api'

function MemoryDetail({ memory, currentUser, isSaved, onToggleSave, onClose, onDeleted, onMemoryChange }) {
  const isMine = memory.authorId === currentUser.id
  const [uploading, setUploading] = useState(false)

  async function handleAddPhoto(e) {
    const file = e.target.files[0]
    e.target.value = '' // so choosing the same file again still triggers onChange
    if (!file) return
    setUploading(true)
    try {
      onMemoryChange(await uploadPhoto(memory.id, file))
    } catch (err) {
      alert(err.message)
    } finally {
      setUploading(false)
    }
  }

  async function handleDeletePhoto(photoId) {
    if (!window.confirm('Delete this photo?')) return
    try {
      onMemoryChange(await api('/api/photos/' + photoId, { method: 'DELETE' }))
    } catch (err) {
      alert(err.message)
    }
  }

  async function handleDelete() {
    if (!window.confirm('Delete this memory?')) return
    try {
      await api('/api/memories/' + memory.id, { method: 'DELETE' })
      onDeleted(memory.id)
    } catch (err) {
      alert(err.message)
    }
  }

  return (
    <div className="memory-detail">
      <button className="link-button" onClick={onClose}>&larr; Back</button>
      <h2>{memory.title}</h2>
      <p className="muted">
        {memory.location.placeName}
        {memory.location.province && ', ' + memory.location.province}
        {memory.yearOfMemory && ' · ' + memory.yearOfMemory}
      </p>
      <p className="muted">by {memory.authorName}</p>

      {memory.photos.map((photo) => (
        <div key={photo.id} className="photo-box">
          <img src={fileUrl(photo.fileUrl)} alt="" className="memory-photo" />
          {isMine && (
            <button className="small-button photo-delete" onClick={() => handleDeletePhoto(photo.id)}>Delete</button>
          )}
        </div>
      ))}

      {isMine && memory.photos.length < 5 && (
        <label className="add-photo">
          {uploading ? 'Uploading...' : '+ Add photo'}
          <input type="file" accept="image/jpeg,image/png,image/webp" hidden
                 disabled={uploading} onChange={handleAddPhoto} />
        </label>
      )}

      <p className="story">{memory.story}</p>

      <div className="form-buttons">
        <button onClick={() => onToggleSave(memory)}>{isSaved ? 'Unsave' : 'Save pin'}</button>
        {isMine && <button onClick={handleDelete}>Delete</button>}
      </div>
    </div>
  )
}

export default MemoryDetail
