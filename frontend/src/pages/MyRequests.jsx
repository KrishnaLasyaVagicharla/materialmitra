import { useEffect, useState } from 'react'
import api from '../api/axios'

export default function MyRequests() {
  const [requests, setRequests] = useState([])
  const [error, setError] = useState('')

  const load = () =>
    api.get('/requests/mine').then((res) => setRequests(res.data)).catch(() => setError('Could not load requests'))

  useEffect(() => { load() }, [])

  const act = async (path) => {
    setError('')
    try {
      await api.post(path)
      load()
    } catch (err) {
      setError(err.response?.data?.message || 'Action failed')
    }
  }

  return (
    <div className="container mt-4">
      <h3>My requests</h3>
      {error && <div className="alert alert-danger">{error}</div>}
      <table className="table table-striped align-middle">
        <thead>
          <tr><th>Listing</th><th>I asked</th><th>Current offer</th><th>Terms</th><th>Status</th><th>Actions</th></tr>
        </thead>
        <tbody>
          {requests.map((r) => (
            <tr key={r.id}>
              <td>{r.listingTitle}</td>
              <td>{r.requestedQty} {r.unit}</td>
              <td>{r.currentQty} {r.unit}</td>
              <td>{r.proposedTerms || '-'}</td>
              <td><span className="badge bg-secondary">{r.status}</span></td>
              <td>
                {r.status === 'COUNTERED' && (
                  <button className="btn btn-sm btn-success me-2"
                          onClick={() => act(`/requests/${r.id}/accept-counter`)}>Accept offer</button>
                )}
                {(r.status === 'PENDING' || r.status === 'COUNTERED') && (
                  <button className="btn btn-sm btn-outline-danger"
                          onClick={() => act(`/requests/${r.id}/cancel`)}>Cancel</button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {requests.length === 0 && <p className="text-muted">You have not made any requests yet.</p>}
    </div>
  )
}