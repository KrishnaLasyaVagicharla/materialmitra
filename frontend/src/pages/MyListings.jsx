import { useEffect, useState } from 'react'
import api from '../api/axios'
import IncomingRequests from './IncomingRequests'

const CATEGORIES = ['WOOD', 'METAL', 'PLASTIC', 'TEXTILE', 'PACKAGING', 'ELECTRONICS', 'GLASS', 'CONSTRUCTION', 'OTHER']
const CONDITIONS = ['NEW', 'GOOD', 'FAIR', 'POOR']
const UNITS = ['KG', 'PIECES', 'LITRES', 'METRES', 'SQUARE_METRES']

const EMPTY = {
  category: 'WOOD', title: '', description: '', composition: '', dimensions: '',
  quantity: '', unit: 'KG', conditionGrade: 'GOOD', location: '', pickupTerms: '',
}

export default function MyListings() {
  const [listings, setListings] = useState([])
  const [form, setForm] = useState(EMPTY)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  const load = () =>
    api.get('/listings/mine').then((res) => setListings(res.data)).catch(() => setError('Could not load listings'))

  useEffect(() => { load() }, [])

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    setMessage('')
    try {
      await api.post('/listings', { ...form, quantity: Number(form.quantity) })
      setMessage('Listing created.')
      setForm(EMPTY)
      load()
    } catch (err) {
      const data = err.response?.data
      const fields = data?.fieldErrors ? Object.values(data.fieldErrors).join(', ') : ''
      setError(fields || data?.message || 'Could not create the listing')
    }
  }

  return (
    <div className="container mt-4">
      <h3>My listings</h3>

      <form onSubmit={submit} className="card card-body mb-4">
        <h5>Add a material</h5>
        <div className="row g-2">
          <div className="col-md-4">
            <label htmlFor="title" className="form-label">Title</label>
            <input id="title" name="title" className="form-control" value={form.title} onChange={change} required />
          </div>
          <div className="col-md-2">
            <label htmlFor="category" className="form-label">Category</label>
            <select id="category" name="category" className="form-select" value={form.category} onChange={change}>
              {CATEGORIES.map((c) => <option key={c}>{c}</option>)}
            </select>
          </div>
          <div className="col-md-2">
            <label htmlFor="quantity" className="form-label">Quantity</label>
            <input id="quantity" name="quantity" type="number" step="0.01" className="form-control"
                   value={form.quantity} onChange={change} required />
          </div>
          <div className="col-md-2">
            <label htmlFor="unit" className="form-label">Unit</label>
            <select id="unit" name="unit" className="form-select" value={form.unit} onChange={change}>
              {UNITS.map((u) => <option key={u}>{u}</option>)}
            </select>
          </div>
          <div className="col-md-2">
            <label htmlFor="conditionGrade" className="form-label">Condition</label>
            <select id="conditionGrade" name="conditionGrade" className="form-select"
                    value={form.conditionGrade} onChange={change}>
              {CONDITIONS.map((c) => <option key={c}>{c}</option>)}
            </select>
          </div>
          <div className="col-md-4">
            <label htmlFor="location" className="form-label">Location</label>
            <input id="location" name="location" className="form-control" value={form.location}
                   onChange={change} required />
          </div>
          <div className="col-md-4">
            <label htmlFor="composition" className="form-label">Composition</label>
            <input id="composition" name="composition" className="form-control" value={form.composition}
                   onChange={change} />
          </div>
          <div className="col-md-4">
            <label htmlFor="dimensions" className="form-label">Dimensions</label>
            <input id="dimensions" name="dimensions" className="form-control" value={form.dimensions}
                   onChange={change} />
          </div>
          <div className="col-md-6">
            <label htmlFor="description" className="form-label">Description</label>
            <input id="description" name="description" className="form-control" value={form.description}
                   onChange={change} />
          </div>
          <div className="col-md-6">
            <label htmlFor="pickupTerms" className="form-label">Pickup terms</label>
            <input id="pickupTerms" name="pickupTerms" className="form-control" value={form.pickupTerms}
                   onChange={change} />
          </div>
        </div>
        {error && <div className="alert alert-danger mt-3 mb-0">{error}</div>}
        {message && <div className="alert alert-success mt-3 mb-0">{message}</div>}
        <button className="btn btn-success mt-3" type="submit">Create listing</button>
      </form>

      <table className="table table-striped">
        <thead>
          <tr><th>Title</th><th>Category</th><th>Condition</th><th>Available</th><th>Status</th></tr>
        </thead>
        <tbody>
          {listings.map((l) => (
            <tr key={l.id}>
              <td>{l.title}</td>
              <td>{l.category}</td>
              <td>{l.conditionGrade}</td>
              <td>{l.availableQuantity} / {l.totalQuantity} {l.unit}</td>
              <td><span className="badge bg-secondary">{l.status}</span></td>
            </tr>
          ))}
        </tbody>
      </table>
            <hr className="my-4" />
      <IncomingRequests />
    </div>
  )
}