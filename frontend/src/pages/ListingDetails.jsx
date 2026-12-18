import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import api from '../api/axios'

export default function ListingDetails() {
  const { id } = useParams()
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  const [listing, setListing] = useState(null)
  const [error, setError] = useState('')
  const [quantity, setQuantity] = useState('')
  const [terms, setTerms] = useState('')
  const [message, setMessage] = useState('')
  const [reqError, setReqError] = useState('')
  const [reason, setReason] = useState('')
  const [flagMessage, setFlagMessage] = useState('')

  useEffect(() => {
    api.get(`/listings/${id}`)
      .then((res) => setListing(res.data))
      .catch((err) => setError(err.response?.data?.message || 'Could not load listing'))
  }, [id])

  const sendRequest = async (e) => {
    e.preventDefault()
    setMessage('')
    setReqError('')
    try {
      await api.post('/requests', { listingId: Number(id), quantity: Number(quantity), terms })
      setMessage('Request sent. The supplier will respond soon.')
      setQuantity('')
      setTerms('')
    } catch (err) {
      const data = err.response?.data
      const fields = data?.fieldErrors ? Object.values(data.fieldErrors).join(', ') : ''
      setReqError(fields || data?.message || 'Could not send the request')
    }
  }

  const sendFlag = async (e) => {
    e.preventDefault()
    setFlagMessage('')
    try {
      await api.post(`/listings/${id}/flags`, { reason })
      setFlagMessage('Thanks. The verifier will review this listing.')
      setReason('')
    } catch (err) {
      setFlagMessage(err.response?.data?.message || 'Could not flag the listing')
    }
  }

  if (error) return <div className="container mt-4"><div className="alert alert-danger">{error}</div></div>
  if (!listing) return <div className="container mt-4">Loading...</div>

  return (
    <div className="container mt-4" style={{ maxWidth: 800 }}>
      <h3>{listing.title}</h3>
      <span className="badge bg-secondary me-1">{listing.category}</span>
      <span className="badge bg-info text-dark me-1">{listing.conditionGrade}</span>
      <span className="badge bg-success">{listing.status}</span>

      <table className="table mt-3">
        <tbody>
          <tr><th>Available</th><td>{listing.availableQuantity} {listing.unit} (of {listing.totalQuantity})</td></tr>
          <tr><th>Description</th><td>{listing.description || '-'}</td></tr>
          <tr><th>Composition</th><td>{listing.composition || '-'}</td></tr>
          <tr><th>Dimensions</th><td>{listing.dimensions || '-'}</td></tr>
          <tr><th>Location</th><td>{listing.location}</td></tr>
          <tr><th>Pickup terms</th><td>{listing.pickupTerms || '-'}</td></tr>
          <tr><th>Supplier</th><td>{listing.supplierName}</td></tr>
        </tbody>
      </table>

      {user.role === 'BUYER' && listing.status === 'ACTIVE' && (
        <form onSubmit={sendRequest} className="card card-body mb-4">
          <h5>Request this material</h5>
          <div className="mb-2">
            <label htmlFor="qty" className="form-label">Quantity ({listing.unit})</label>
            <input id="qty" type="number" step="0.01" className="form-control"
                   value={quantity} onChange={(e) => setQuantity(e.target.value)} required />
          </div>
          <div className="mb-2">
            <label htmlFor="terms" className="form-label">Pickup terms or message (optional)</label>
            <input id="terms" className="form-control" value={terms}
                   onChange={(e) => setTerms(e.target.value)} />
          </div>
          {reqError && <div className="alert alert-danger">{reqError}</div>}
          {message && <div className="alert alert-success">{message}</div>}
          <button className="btn btn-success" type="submit">Send request</button>
        </form>
      )}

      {user.role !== 'VERIFIER' && (
        <form onSubmit={sendFlag} className="card card-body">
          <h6>Report a problem with this listing</h6>
          <div className="mb-2">
            <label htmlFor="reason" className="form-label">Reason</label>
            <input id="reason" className="form-control" value={reason}
                   onChange={(e) => setReason(e.target.value)} required />
          </div>
          {flagMessage && <div className="alert alert-info">{flagMessage}</div>}
          <button className="btn btn-outline-danger btn-sm" type="submit">Flag listing</button>
        </form>
      )}
    </div>
  )
}