import { useEffect, useState } from 'react'
import api from '../api/axios'

export default function NotificationBell() {
  const [count, setCount] = useState(0)
  const [items, setItems] = useState([])
  const [open, setOpen] = useState(false)

  const loadCount = () =>
    api.get('/notifications/unread-count')
      .then((res) => setCount(res.data.count))
      .catch(() => {})

  const loadItems = () =>
    api.get('/notifications')
      .then((res) => setItems(res.data))
      .catch(() => {})

  // Check for new notifications every 15 seconds
  useEffect(() => {
    loadCount()
    const timer = setInterval(loadCount, 15000)
    return () => clearInterval(timer)
  }, [])

  const toggle = async () => {
    const next = !open
    setOpen(next)
    if (next) {
      await loadItems()
      if (count > 0) {
        await api.post('/notifications/read-all').catch(() => {})
        setCount(0)
      }
    }
  }

  return (
    <div className="position-relative me-3">
      <button className="btn btn-outline-light btn-sm" onClick={toggle} aria-label="Notifications">
        Notifications
        {count > 0 && <span className="badge bg-danger ms-1">{count}</span>}
      </button>
      {open && (
        <div className="card position-absolute end-0 mt-2 shadow"
             style={{ width: 340, maxHeight: 400, overflowY: 'auto', zIndex: 1050 }}>
          <ul className="list-group list-group-flush">
            {items.map((n) => (
              <li key={n.id} className={`list-group-item small ${n.read ? '' : 'fw-bold'}`}>
                {n.message}
                <div className="text-muted fw-normal">{n.createdAt.replace('T', ' ').slice(0, 16)}</div>
              </li>
            ))}
            {items.length === 0 && <li className="list-group-item text-muted small">No notifications yet.</li>}
          </ul>
        </div>
      )}
    </div>
  )
}