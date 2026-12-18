import { useEffect, useState } from 'react'
import api from '../api/axios'

const CATEGORIES = ['WOOD', 'METAL', 'PLASTIC', 'TEXTILE', 'PACKAGING', 'ELECTRONICS', 'GLASS', 'CONSTRUCTION', 'OTHER']
const UNITS = ['KG', 'PIECES', 'LITRES', 'METRES', 'SQUARE_METRES']

const EMPTY = {
  category: 'WOOD', title: '', quantity: '', unit: 'KG',
  location: '', maxBudget: '', notes: '',
}

export default function PostNeed() {
  const [form, setForm] = useState(EMPTY)
  const [sendToAll, setSendToAll] = useState(true)
  const [suppliers, setSuppliers] = useState([])
  const [chosen, setChosen] = useState([])
  const [mine, setMine] = useState([])
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  const loadMine = () =>
    api.get('/requirements/mine').then((res) => setMine(res.data)).catch(() => {})

  useEffect(() => {
    api.get('/requirements/suppliers').then((res) => setSuppliers(res.data)).catch(() => {})
    loadMine()
  }, [])

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const toggle = (id) =>
    setChosen(chosen.includes(id) ? chosen.filter((x) => x !== id) : [...chosen, id])

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    setMessage('')
    try {
      await api.post('/requirements', {
        ...form,
        quantity: Number(form.quantity),
        maxBudget: form.maxBudget === '' ? null : Number(form.maxBudget),
        sendToAll,
        supplierIds: sendToAll ? [] : chosen,
      })
      setMessage('Your need was sent to the suppliers.')
      setForm(EMPTY)
      setChosen([])
      loadMine()
    } catch (err) {
      const data = err.response?.data
      const fields = data?.fieldErrors ? Object.values(data.fieldErrors).join(', ') : ''
      setError(fields || data?.message || 'Could not send your need')
    }
  }

  return (
    <div className="container mt-4">
      <h3>Post a need</h3>
      <p className="text-muted">Describe what you are looking for. The budget is only shown to suppliers; no payment happens on the platform.</p>

      <form onSubmit={submit} className="card card-body mb-4">
        <div className="row g-2">
          <div className="col-md-4">
            <label htmlFor="title" className="form-label">What do you need?</label>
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
            <label htmlFor="maxBudget" className="form-label">Max budget (optional)</label>
            <input id="maxBudget" name="maxBudget" type="number" step="0.01" className="form-control"
                   value={form.maxBudget} onChange={change} />
          </div>
          <div className="col-md-4">
            <label htmlFor="location" className="form-label">Preferred location</label>
            <input id="location" name="location" className="form-control" value={form.location}
                   onChange={change} required />
          </div>
          <div className="col-md-8">
            <label htmlFor="notes" className="form-label">Notes (optional)</label>
            <input id="notes" name="notes" className="form-control" value={form.notes} onChange={change} />
          </div>
        </div>

        <div className="mt-3">
          <div className="form-check form-check-inline">
            <input className="form-check-input" type="radio" id="all" checked={sendToAll}
                   onChange={() => setSendToAll(true)} />
            <label className="form-check-label" htmlFor="all">Send to all suppliers</label>
          </div>
          <div className="form-check form-check-inline">
            <input className="form-check-input" type="radio" id="some" checked={!sendToAll}
                   onChange={() => setSendToAll(false)} />
            <label className="form-check-label" htmlFor="some">Send to selected suppliers</label>
          </div>
        </div>

        {!sendToAll && (
          <div className="mt-2 d-flex flex-wrap gap-3">
            {suppliers.map((s) => (
              <div className="form-check" key={s.id}>
                <input className="form-check-input" type="checkbox" id={`s${s.id}`}
                       checked={chosen.includes(s.id)} onChange={() => toggle(s.id)} />
                <label className="form-check-label" htmlFor={`s${s.id}`}>{s.name}</label>
              </div>
            ))}
          </div>
        )}

        {error && <div className="alert alert-danger mt-3 mb-0">{error}</div>}
        {message && <div className="alert alert-success mt-3 mb-0">{message}</div>}
        <button className="btn btn-success mt-3" type="submit">Send need</button>
      </form>

      <h5>My posted needs</h5>
      <table className="table table-striped">
        <thead>
          <tr><th>Need</th><th>Category</th><th>Quantity</th><th>Location</th><th>Sent to</th><th>Status</th></tr>
        </thead>
        <tbody>
          {mine.map((r) => (
            <tr key={r.id}>
              <td>{r.title}</td>
              <td>{r.category}</td>
              <td>{r.quantity} {r.unit}</td>
              <td>{r.location}</td>
              <td>{r.sendToAll ? 'All suppliers' : 'Selected suppliers'}</td>
              <td><span className="badge bg-secondary">{r.status}</span></td>
            </tr>
          ))}
        </tbody>
      </table>
      {mine.length === 0 && <p className="text-muted">You have not posted any needs yet.</p>}
    </div>
  )
}