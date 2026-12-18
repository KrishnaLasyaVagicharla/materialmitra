import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../api/axios'

export default function BuyerNeeds() {
  const [needs, setNeeds] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    api.get('/requirements/for-me')
      .then((res) => setNeeds(res.data))
      .catch(() => setError('Could not load buyer needs'))
  }, [])

  return (
    <div className="container mt-4">
      <h3>Buyer needs</h3>
      <p className="text-muted">Buyers looking for materials. If you have a match, list it so they can request it.</p>
      {error && <div className="alert alert-danger">{error}</div>}
      <table className="table table-striped align-middle">
        <thead>
          <tr><th>Need</th><th>Buyer</th><th>Category</th><th>Quantity</th><th>Location</th><th>Budget</th><th>Notes</th></tr>
        </thead>
        <tbody>
          {needs.map((r) => (
            <tr key={r.id}>
              <td>{r.title}</td>
              <td>{r.buyerName}</td>
              <td><span className={`badge cat-${r.category}`}>{r.category}</span></td>
              <td>{r.quantity} {r.unit}</td>
              <td>{r.location}</td>
              <td>{r.maxBudget ?? '-'}</td>
              <td>{r.notes || '-'}</td>
            </tr>
          ))}
        </tbody>
      </table>
      {needs.length === 0 && <p className="text-muted">No buyer needs for you right now.</p>}
      <Link to="/my-listings" className="btn btn-outline-success">Add a listing</Link>
    </div>
  )
}