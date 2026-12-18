import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../api/axios'

const CATEGORIES = ['WOOD', 'METAL', 'PLASTIC', 'TEXTILE', 'PACKAGING', 'ELECTRONICS', 'GLASS', 'CONSTRUCTION', 'OTHER']
const CONDITIONS = ['NEW', 'GOOD', 'FAIR', 'POOR']
const EMPTY = { keyword: '', category: '', conditionGrade: '', location: '' }

export default function Marketplace() {
  const [filters, setFilters] = useState(EMPTY)
  const [applied, setApplied] = useState(EMPTY)
  const [page, setPage] = useState(0)
  const [data, setData] = useState({ content: [], totalPages: 0, totalElements: 0 })
  const [error, setError] = useState('')

  useEffect(() => {
    const params = { page, size: 9 }
    Object.entries(applied).forEach(([k, v]) => { if (v) params[k] = v })
    api.get('/listings', { params })
      .then((res) => { setData(res.data); setError('') })
      .catch((err) => setError(err.response?.data?.message || 'Could not load listings'))
  }, [applied, page])

  const change = (e) => setFilters({ ...filters, [e.target.name]: e.target.value })

  const search = (e) => {
    e.preventDefault()
    setPage(0)
    setApplied(filters)
  }

  const clear = () => {
    setFilters(EMPTY)
    setPage(0)
    setApplied(EMPTY)
  }

  const pickCategory = (c) => {
    const next = { ...applied, category: c }
    setFilters(next)
    setApplied(next)
    setPage(0)
  }

  return (
    <div className="container mt-4">
      <div className="market-hero mb-4">
        <h3>Marketplace</h3>
        <p>Find reusable materials from suppliers near you.</p>
      </div>

      <div className="cat-chips mb-3">
        <button type="button" className={`cat-chip ${applied.category === '' ? 'active' : ''}`}
                onClick={() => pickCategory('')}>All</button>
        {CATEGORIES.map((c) => (
          <button type="button" key={c}
                  className={`cat-chip ${applied.category === c ? 'active' : ''}`}
                  onClick={() => pickCategory(c)}>{c}</button>
        ))}
      </div>

      <form className="row g-2 mb-3" onSubmit={search}>
        <div className="col-md-4">
          <input name="keyword" className="form-control" placeholder="Search keyword"
                 aria-label="Keyword" value={filters.keyword} onChange={change} />
        </div>
        <div className="col-md-3">
          <select name="conditionGrade" className="form-select" aria-label="Condition"
                  value={filters.conditionGrade} onChange={change}>
            <option value="">Any condition</option>
            {CONDITIONS.map((c) => <option key={c} value={c}>{c}</option>)}
          </select>
        </div>
        <div className="col-md-3">
          <input name="location" className="form-control" placeholder="Location"
                 aria-label="Location" value={filters.location} onChange={change} />
        </div>
        <div className="col-md-2 d-flex gap-2">
          <button className="btn btn-success" type="submit">Search</button>
          <button className="btn btn-outline-secondary" type="button" onClick={clear}>Clear</button>
        </div>
      </form>

      {error && <div className="alert alert-danger">{error}</div>}
      <p className="text-muted">{data.totalElements} listing(s) found</p>

      <div className="row">
        {data.content.map((l) => (
          <div className="col-md-4 mb-4" key={l.id}>
            <div className="card h-100 listing-card">
              <div className="listing-img-wrap">
                {l.imageUrl && <img className="listing-img" src={l.imageUrl} alt={l.title} />}
                {!l.imageUrl && <div className="listing-img" />}
                <span className={`badge cat-${l.category}`}>{l.category}</span>
              </div>
              <div className="card-body">
                <h5 className="card-title">{l.title}</h5>
                <span className="badge bg-info text-dark">{l.conditionGrade}</span>
                <p className="mt-2 mb-1"><strong>{l.availableQuantity}</strong> {l.unit} available
                  <span className="text-muted"> of {l.totalQuantity}</span></p>
                <p className="mb-1 small text-muted">{l.location} &middot; by {l.supplierName}</p>
                <Link to={`/listings/${l.id}`} className="btn btn-sm btn-outline-success mt-2">View details</Link>
              </div>
            </div>
          </div>
        ))}
      </div>

      <div className="d-flex justify-content-center align-items-center gap-3 my-3">
        <button className="btn btn-outline-secondary btn-sm" disabled={page === 0}
                onClick={() => setPage(page - 1)}>Previous</button>
        <span>Page {data.totalPages === 0 ? 0 : page + 1} of {data.totalPages}</span>
        <button className="btn btn-outline-secondary btn-sm" disabled={page + 1 >= data.totalPages}
                onClick={() => setPage(page + 1)}>Next</button>
      </div>
    </div>
  )
}