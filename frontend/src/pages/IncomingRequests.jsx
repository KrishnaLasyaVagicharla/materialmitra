import { useEffect, useState } from 'react'
import api from '../api/axios'

export default function IncomingRequests() {
  const [requests, setRequests] = useState([])
  const [counters, setCounters] = useState({})
  const [error, setError] = useState('')

  const load = () =>
    api.get('/requests/incoming').then((res) => setRequests(res.data)).catch(() => setError('Could not load requests'))

  useEffect(() => { load() }, [])

  const act = async (path, body) => {
    setError('')
    try {
      await api.post(path, body)
      load()
    } catch (err) {
      const data = err.response?.data
      const fields = data?.fieldErrors ? Object.values(data.fieldErrors).join(', ') : ''
      setError(fields || data?.message || 'Action failed')
    }
  }

  return (
    <div className="container mt-4">
      <h3>Incoming requests</h3>
      {error && <div className="alert alert-danger">{error}</div>}
      <table className="table table-striped align-middle">
        <thead>
          <tr><th>Listing</th><th>Buyer</th><th>Asked</th><th>Current</th><th>Status</th><th>Actions</th></tr>
        </thead>
        <tbody>
          {requests.map((r) => (
            <tr key={r.id}>
              <td>{r.listingTitle}</td>
              <td>{r.buyerName}</td>
              <td>{r.requestedQty} {r.unit}</td>
              <td>{r.currentQty} {r.unit}</td>
              <td><span className="badge bg-secondary">{r.status}</span></td>
              <td>
                {r.status === 'PENDING' && (
                  <div className="d-flex gap-2 flex-wrap">
                    <button className="btn btn-sm btn-success"
                            onClick={() => act(`/requests/${r.id}/accept`)}>Accept</button>
                    <button className="btn btn-sm btn-outline-danger"
                            onClick={() => act(`/requests/${r.id}/reject`)}>Reject</button>
                    <input type="number" step="0.01" className="form-control form-control-sm"
                           style={{ width: 90 }} placeholder="Qty" aria-label="Counter quantity"
                           value={counters[r.id] || ''}
                           onChange={(e) => setCounters({ ...counters, [r.id]: e.target.value })} />
                    <button className="btn btn-sm btn-outline-primary"
                            onClick={() => act(`/requests/${r.id}/counter`,
                              { quantity: Number(counters[r.id]), terms: 'Counter offer' })}>Counter</button>
                  </div>
                )}
                {r.status === 'COUNTERED' && <span className="text-muted">Waiting for the buyer</span>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}