// simple clickable list of memories, used on the dashboard, profile and map
function MemoryList({ memories, onSelect, emptyText }) {
  if (memories.length === 0) {
    return <p className="muted">{emptyText}</p>
  }

  return (
    <ul className="memory-list">
      {memories.map((m) => (
        <li key={m.id} onClick={() => onSelect(m)}>
          <strong>{m.title}</strong>
          <span className="muted">
            {' · '}{m.location.placeName}
            {m.yearOfMemory && ' · ' + m.yearOfMemory}
          </span>
        </li>
      ))}
    </ul>
  )
}

export default MemoryList
