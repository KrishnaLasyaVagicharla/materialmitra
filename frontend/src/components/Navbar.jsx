import { Link, useNavigate } from 'react-router-dom'
import NotificationBell from './NotificationBell'

export default function Navbar() {
  const navigate = useNavigate()
  const user = JSON.parse(localStorage.getItem('user') || 'null')

  const logout = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    navigate('/login')
  }

  if (!user) return null

  return (
    <nav className="navbar navbar-expand navbar-dark bg-success px-3">
      <Link className="navbar-brand" to="/dashboard">MaterialMitra</Link>
      <div className="navbar-nav me-auto">
        <Link className="nav-link" to="/dashboard">Dashboard</Link>
        <Link className="nav-link" to="/marketplace">Marketplace</Link>
        {user.role === 'SUPPLIER' && <Link className="nav-link" to="/my-listings">My listings</Link>}
        {user.role === 'SUPPLIER' && <Link className="nav-link" to="/incoming-requests">Requests</Link>}
        {user.role === 'BUYER' && <Link className="nav-link" to="/my-requests">My requests</Link>}
                {user.role === 'BUYER' && <Link className="nav-link" to="/post-need">Post a need</Link>}
        {user.role === 'SUPPLIER' && <Link className="nav-link" to="/buyer-needs">Buyer needs</Link>}
        {user.role !== 'VERIFIER' && <Link className="nav-link" to="/exchanges">Exchanges</Link>}
        {user.role === 'VERIFIER' && <Link className="nav-link" to="/moderation">Moderation</Link>}
        <Link className="nav-link" to="/reports">Reports</Link>
      </div>
     <NotificationBell />
      <span className="navbar-text me-3">{user.name} ({user.role})</span>
      <button className="btn btn-outline-light btn-sm" onClick={logout}>Log out</button>
    </nav>
  )
}