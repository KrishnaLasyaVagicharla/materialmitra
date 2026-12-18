import { useEffect, useState } from 'react'
import api from '../api/axios'

export default function Moderation() {
  const [disputes, setDisputes] = useState([])
  const [flags, setFlags] = useState([])
  const [finalQty, setFinalQty] = useState({})
  const [disputeNote, setDisputeNote] = useState({})
  const [flagNote, setFlagNote] = useState({})
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  const load = () => {
    api.get('/verifier/disputes').then((res) => setDisputes(res.data)).catch(() => setError('Could not load disputes'))
    api.get('/verifier/flags').then((res) => setFlags(res.data)).catch(() => setError('Could not load flags'))
  }

  useEffect(() => { load() }, [])

  const act = async (path, body, okMessage) => {
    setError('')
    setMessage('')
    try {
      await api.post(path, body)
      setMessage(okMessage)
      load()
    } catch (err) {
      const data = err.response?.data
      const fields = data?.fieldErrors ? Object.values(data.fieldErrors).join(', ') : ''
      setError(fields || data?.message || 'Action failed')
    }
  }

  return (
    <div className="container mt-4">
      <h3>Moderation</h3>
      {error && <div className="alert alert-danger">{error}</div>}
      {message && <div className="alert alert-success">{message}</div>}

      <h5 className="mt-4">Disputed handovers</h5>
      <table className="table table-striped align-middle">
        <thead>
          <tr>
            <th>Material</th><th>Supplier said</th><th>Buyer said</th><th>Agreed</th><th>Decision</th>
          </tr>
        </thead>
        <tbody>
          {disputes.map((d) => (
            <tr key={d.exchangeId}>
              <td>{d.listingTitle}<div className="small text-muted">{d.supplierName} / {d.buyerName}</div></td>
              <td>{d.supplierQty} {d.unit}</td>
              <td>{d.buyerQty} {d.unit}</td>
              <td>{d.agreedQty} {d.unit}</td>
              <td>
                <div className="d-flex gap-2 flex-wrap">
                  <input type="number" step="0.01" className="form-control form-control-sm"
                         style={{ width: 100 }} placeholder="Final qty" aria-label="Final quantity"
                         value={finalQty[d.exchangeId] || ''}
                         onChange={(e) => setFinalQty({ ...finalQty, [d.exchangeId]: e.target.value })} />
                  <input className="form-control form-control-sm" style={{ width: 200 }}
                         placeholder="Note (required)" aria-label="Decision note"
                         value={disputeNote[d.exchangeId] || ''}
                         onChange={(e) => setDisputeNote({ ...disputeNote, [d.exchangeId]: e.target.value })} />
                  <button className="btn btn-sm btn-success"
                          onClick={() => act(`/verifier/disputes/${d.exchangeId}/resolve`,
                            { finalQuantity: Number(finalQty[d.exchangeId]), note: disputeNote[d.exchangeId] || '' },
                            'Dispute resolved.')}>Resolve</button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {disputes.length === 0 && <p className="text-muted">No disputed handovers.</p>}

      <h5 className="mt-5">Flagged listings</h5>
      <table className="table table-striped align-middle">
        <thead>
          <tr><th>Listing</th><th>Reported by</th><th>Reason</th><th>Decision</th></tr>
        </thead>
        <tbody>
          {flags.map((f) => (
            <tr key={f.id}>
              <td>{f.listingTitle}<div className="small text-muted">{f.listingStatus}</div></td>
              <td>{f.reporterName}</td>
              <td>{f.reason}</td>
              <td>
                <div className="d-flex gap-2 flex-wrap">
                  <input className="form-control form-control-sm" style={{ width: 200 }}
                         placeholder="Note (required)" aria-label="Review note"
                         value={flagNote[f.id] || ''}
                         onChange={(e) => setFlagNote({ ...flagNote, [f.id]: e.target.value })} />
                  <button className="btn btn-sm btn-danger"
                          onClick={() => act(`/verifier/flags/${f.id}/review`,
                            { decision: 'UPHELD', note: flagNote[f.id] || '' },
                            'Flag upheld. Listing removed.')}>Uphold</button>
                  <button className="btn btn-sm btn-outline-secondary"
                          onClick={() => act(`/verifier/flags/${f.id}/review`,
                            { decision: 'DISMISSED', note: flagNote[f.id] || '' },
                            'Flag dismissed. Listing restored.')}>Dismiss</button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {flags.length === 0 && <p className="text-muted">No open flags.</p>}
    </div>
  )
}