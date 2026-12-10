import { api } from '../api'

function MemoryDetail({ memory, currentUser, isSaved, onToggleSave, onClose, onDeleted }) {
  const isMine = memory.authorId === currentUser.id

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
        <img key={photo.id} src={photo.fileUrl} alt="" className="memory-photo" />
      ))}

      <p className="story">{memory.story}</p>

      <div className="form-buttons">
        <button onClick={() => onToggleSave(memory)}>{isSaved ? 'Unsave' : 'Save pin'}</button>
        {isMine && <button onClick={handleDelete}>Delete</button>}
      </div>
    </div>
  )
}

export default MemoryDetail
