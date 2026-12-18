import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../api/axios'

export default function Dashboard() {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  const [stats, setStats] = useState([])

  useEffect(() => {
    const load = async () => {
      try {
        if (user.role === 'SUPPLIER') {
          const [l, r, x] = await Promise.all([
            api.get('/listings/mine'), api.get('/requests/incoming'), api.get('/exchanges/mine')])
          setStats([
            ['My listings', l.data.length, 'tile-blue'],
            ['Pending requests', r.data.filter((q) => q.status === 'PENDING').length, 'tile-orange'],
            ['Active exchanges', x.data.filter((e) => e.status === 'SCHEDULED' || e.status === 'PENDING_SCHEDULE').length, 'tile-teal'],
            ['Verified', x.data.filter((e) => e.status === 'VERIFIED').length, 'tile-purple'],
          ])
        } else if (user.role === 'BUYER') {
          const [r, x] = await Promise.all([api.get('/requests/mine'), api.get('/exchanges/mine')])
          setStats([
            ['My requests', r.data.length, 'tile-blue'],
            ['Offers to answer', r.data.filter((q) => q.status === 'COUNTERED').length, 'tile-orange'],
            ['Active exchanges', x.data.filter((e) => e.status === 'SCHEDULED' || e.status === 'PENDING_SCHEDULE').length, 'tile-teal'],
            ['Verified', x.data.filter((e) => e.status === 'VERIFIED').length, 'tile-purple'],
          ])
        } else {
          const [d, f] = await Promise.all([api.get('/verifier/disputes'), api.get('/verifier/flags')])
          setStats([
            ['Open disputes', d.data.length, 'tile-orange'],
            ['Open flags', f.data.length, 'tile-purple'],
          ])
        }
      } catch (e) { /* tiles stay empty */ }
    }
    load()
  }, [])

  const links = {
    SUPPLIER: [['/my-listings', 'Create listings and answer requests'], ['/exchanges', 'Schedule pickups and confirm handovers']],
    BUYER: [['/marketplace', 'Find materials'], ['/my-requests', 'Track and accept offers'], ['/exchanges', 'Schedule pickups and confirm handovers']],
    VERIFIER: [['/moderation', 'Resolve disputes and review flags']],
  }[user.role] || []

  return (
    <div className="container mt-4">
      <div className="dash-hero mb-4">
        <h3>Welcome, {user.name}</h3>
        <p>Signed in as {user.role}. Give materials a second life.</p>
      </div>
      <div className="row g-3 mb-4">
        {stats.map(([label, value, tile]) => (
          <div className="col-6 col-md-3" key={label}>
            <div className={`stat-tile ${tile}`}>
              <div className="num">{value}</div>
              <div className="lbl">{label}</div>
            </div>
          </div>
        ))}
      </div>
      <div className="row g-3">
        {links.map(([to, label]) => (
          <div className="col-md-4" key={to}><Link to={to} className="quick-link">{label}</Link></div>
        ))}
        <div className="col-md-4"><Link to="/reports" className="quick-link">View the circularity report</Link></div>
      </div>
    </div>
  )
}