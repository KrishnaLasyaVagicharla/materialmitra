import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../api/axios'

export default function NotificationBell() {
  const [count, setCount] = useState(0)
  const [items, setItems] = useState([])
  const [open, setOpen] = useState(false)
  const navigate = useNavigate()
  const user = JSON.parse(localStorage.getItem('user') || '{}')

  const loadCount = () =>
    api.get('/notifications/unread-count')
      .then((res) => setCount(res.data.count))
      .catch(() => {})

  const loadItems = () =>
    api.get('/notifications')
      .then((res) => setItems(res.data))
      .catch(() => {})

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

  // Decide which page a notification opens, based on its text and the user's role
  const target = (message) => {
    if (user.role === 'VERIFIER') return '/moderation'
    const m = message.toLowerCase()
    if (m.includes('pickup') || m.includes('handover') || m.includes('verified')) return '/exchanges'
    if (m.includes('needs') && user.role === 'SUPPLIER') return '/buyer-needs'
    if (user.role === 'SUPPLIER') return '/incoming-requests'
    return '/my-requests'
  }

  const go = (message) => {
    setOpen(false)
    navigate(target(message))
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
              <li key={n.id}
                  className={`list-group-item list-group-item-action small ${n.read ? '' : 'fw-bold'}`}
                  style={{ cursor: 'pointer' }}
                  onClick={() => go(n.message)}>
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