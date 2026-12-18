import { useEffect, useState } from 'react'
import { BarChart, Bar, XAxis, YAxis, Tooltip, Legend, CartesianGrid, ResponsiveContainer } from 'recharts'
import api from '../api/axios'

const CATEGORIES = ['WOOD', 'METAL', 'PLASTIC', 'TEXTILE', 'PACKAGING', 'ELECTRONICS', 'GLASS', 'CONSTRUCTION', 'OTHER']

export default function Reports() {
  const [filters, setFilters] = useState({ from: '', to: '', category: '' })
  const [rows, setRows] = useState([])
  const [error, setError] = useState('')

  const load = (f) => {
    const params = {}
    Object.entries(f).forEach(([k, v]) => { if (v) params[k] = v })
    api.get('/reports/circularity', { params })
      .then((res) => { setRows(res.data); setError('') })
      .catch((err) => setError(err.response?.data?.message || 'Could not load the report'))
  }

  useEffect(() => { load(filters) }, [])

  const change = (e) => setFilters({ ...filters, [e.target.name]: e.target.value })

  const submit = (e) => {
    e.preventDefault()
    load(filters)
  }

  const chartData = rows.map((r) => ({
    name: `${r.category} (${r.unit})`,
    Listed: Number(r.listedQty),
    Requested: Number(r.requestedQty),
    Reserved: Number(r.reservedQty),
    Verified: Number(r.verifiedQty),
  }))

  return (
    <div className="container mt-4">
      <h3>Circularity report</h3>
      <p className="text-muted">
        Totals come from recorded events. Only the Verified column counts as material reused.
        Quantities are grouped by unit and are not added across units.
      </p>

      <form className="row g-2 mb-3" onSubmit={submit}>
        <div className="col-md-3">
          <label htmlFor="from" className="form-label">From</label>
          <input id="from" name="from" type="date" className="form-control" value={filters.from} onChange={change} />
        </div>
        <div className="col-md-3">
          <label htmlFor="to" className="form-label">To</label>
          <input id="to" name="to" type="date" className="form-control" value={filters.to} onChange={change} />
        </div>
        <div className="col-md-3">
          <label htmlFor="category" className="form-label">Category</label>
          <select id="category" name="category" className="form-select" value={filters.category} onChange={change}>
            <option value="">All categories</option>
            {CATEGORIES.map((c) => <option key={c} value={c}>{c}</option>)}
          </select>
        </div>
        <div className="col-md-3 d-flex align-items-end">
          <button className="btn btn-success" type="submit">Apply</button>
        </div>
      </form>

      {error && <div className="alert alert-danger">{error}</div>}

      {rows.length > 0 && (
        <div style={{ width: '100%', height: 320 }} className="mb-4">
          <ResponsiveContainer>
            <BarChart data={chartData}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="name" />
              <YAxis />
              <Tooltip />
              <Legend />
              <Bar dataKey="Listed" fill="#6c757d" />
              <Bar dataKey="Requested" fill="#0dcaf0" />
              <Bar dataKey="Reserved" fill="#ffc107" />
              <Bar dataKey="Verified" fill="#198754" />
            </BarChart>
          </ResponsiveContainer>
        </div>
      )}

      <table className="table table-striped">
        <thead>
          <tr><th>Category</th><th>Unit</th><th>Listed</th><th>Requested</th><th>Reserved</th><th>Verified (reused)</th></tr>
        </thead>
        <tbody>
          {rows.map((r) => (
            <tr key={`${r.category}-${r.unit}`}>
              <td>{r.category}</td>
              <td>{r.unit}</td>
              <td>{r.listedQty}</td>
              <td>{r.requestedQty}</td>
              <td>{r.reservedQty}</td>
              <td><strong>{r.verifiedQty}</strong></td>
            </tr>
          ))}
        </tbody>
      </table>
      {rows.length === 0 && !error && <p className="text-muted">No data for these filters.</p>}
    </div>
  )
}