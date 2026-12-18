import { useEffect, useState } from 'react'
import api from '../api/axios'

export default function Exchanges() {
  const [exchanges, setExchanges] = useState([])
  const [slots, setSlots] = useState({})
  const [qtys, setQtys] = useState({})
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  const load = () =>
    api.get('/exchanges/mine').then((res) => setExchanges(res.data)).catch(() => setError('Could not load exchanges'))

  useEffect(() => { load() }, [])

  const act = async (path, body) => {
    setError('')
    setMessage('')
    try {
      const res = await api.post(path, body)
      if (res.data?.message) setMessage(res.data.message)
      load()
    } catch (err) {
      const data = err.response?.data
      const fields = data?.fieldErrors ? Object.values(data.fieldErrors).join(', ') : ''
      setError(fields || data?.message || 'Action failed')
    }
  }

  const fmt = (s) => (s ? s.replace('T', ' ').slice(0, 16) : 'Not scheduled')

  return (
    <div className="container mt-4">
      <h3>Exchanges</h3>
      {error && <div className="alert alert-danger">{error}</div>}
      {message && <div className="alert alert-success">{message}</div>}
      <table className="table table-striped align-middle">
        <thead>
          <tr>
            <th>Material</th><th>Supplier</th><th>Buyer</th><th>Agreed</th>
            <th>Pickup</th><th>Status</th><th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {exchanges.map((x) => (
            <tr key={x.id}>
              <td>{x.listingTitle}</td>
              <td>{x.supplierName}</td>
              <td>{x.buyerName}</td>
              <td>{x.agreedQty} {x.unit}</td>
              <td>{fmt(x.pickupSlot)}</td>
              <td><span className="badge bg-secondary">{x.status}</span></td>
              <td>
                {(x.status === 'PENDING_SCHEDULE' || x.status === 'SCHEDULED') && (
                  <div className="d-flex gap-2 flex-wrap mb-2">
                    <input type="datetime-local" className="form-control form-control-sm"
                           style={{ width: 210 }} aria-label="Pickup time"
                           value={slots[x.id] || ''}
                           onChange={(e) => setSlots({ ...slots, [x.id]: e.target.value })} />
                    <button className="btn btn-sm btn-outline-primary"
                            onClick={() => act(`/exchanges/${x.id}/schedule`,
                              { pickupSlot: slots[x.id] ? slots[x.id] + ':00' : null })}>
                      {x.status === 'SCHEDULED' ? 'Reschedule' : 'Schedule'}
                    </button>
                  </div>
                )}
                {x.status === 'SCHEDULED' && (
                  <div className="d-flex gap-2 flex-wrap">
                    <input type="number" step="0.01" className="form-control form-control-sm"
                           style={{ width: 110 }} placeholder="Qty handed over"
                           aria-label="Quantity handed over"
                           value={qtys[x.id] || ''}
                           onChange={(e) => setQtys({ ...qtys, [x.id]: e.target.value })} />
                    <button className="btn btn-sm btn-success"
                            onClick={() => act(`/exchanges/${x.id}/handover`,
                              { quantity: Number(qtys[x.id]) })}>Confirm handover</button>
                  </div>
                )}
                {x.status === 'DISPUTED' && <span className="text-warning">Waiting for the verifier</span>}
                {x.status === 'VERIFIED' && <span className="text-success">Completed and verified</span>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {exchanges.length === 0 && <p className="text-muted">No exchanges yet.</p>}
    </div>
  )
}