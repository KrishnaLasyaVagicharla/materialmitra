import { Link } from 'react-router-dom'

export default function Dashboard() {
  const user = JSON.parse(localStorage.getItem('user') || '{}')

  const actions = {
    SUPPLIER: [
      ['/my-listings', 'Create listings and answer requests'],
      ['/exchanges', 'Schedule pickups and confirm handovers'],
    ],
    BUYER: [
      ['/marketplace', 'Find materials'],
      ['/my-requests', 'Track and accept offers'],
      ['/exchanges', 'Schedule pickups and confirm handovers'],
    ],
    VERIFIER: [
      ['/moderation', 'Resolve disputes and review flags'],
    ],
  }[user.role] || []

  return (
    <div className="container mt-5">
      <h3>Welcome, {user.name}</h3>
      <p className="text-muted">Signed in as {user.role}</p>
      <div className="list-group" style={{ maxWidth: 480 }}>
        {actions.map(([to, label]) => (
          <Link key={to} to={to} className="list-group-item list-group-item-action">{label}</Link>
        ))}
        <Link to="/reports" className="list-group-item list-group-item-action">View the circularity report</Link>
      </div>
    </div>
  )
}