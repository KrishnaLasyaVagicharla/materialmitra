import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import api from '../api/axios'
import PasswordInput from '../components/PasswordInput'

export default function Login() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const navigate = useNavigate()

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    try {
      const res = await api.post('/auth/login', { email, password })
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('user', JSON.stringify(res.data))
      navigate('/dashboard')
    } catch (err) {
      setError(err.response?.data?.message || 'Could not reach the server')
    }
  }

  return (
    <div className="auth-bg">
      <div className="auth-shell">
        <div className="auth-side">
          <h2>MaterialMitra</h2>
          <p>Give reusable materials a second life through trusted local exchange.</p>
          <ul>
            <li>List leftover materials in minutes</li>
            <li>Find what you need nearby</li>
            <li>Negotiate quantity and pickup</li>
            <li>Verified handover and reuse reports</li>
          </ul>
        </div>
        <div className="auth-form">
          <h3 className="mb-1">Welcome back</h3>
          <p className="text-muted">Log in to continue</p>
          <form onSubmit={handleSubmit}>
            <div className="mb-3">
              <label htmlFor="email" className="form-label">Email</label>
              <input id="email" type="email" className="form-control" value={email}
                     onChange={(e) => setEmail(e.target.value)} required />
            </div>
            <div className="mb-3">
              <label htmlFor="password" className="form-label">Password</label>
              <PasswordInput id="password" name="password" value={password}
                             onChange={(e) => setPassword(e.target.value)} required />
            </div>
            {error && <div className="alert alert-danger">{error}</div>}
            <button type="submit" className="btn btn-primary w-100">Log in</button>
          </form>
          <p className="mt-3 mb-0">New here? <Link to="/register">Create an account</Link></p>
        </div>
      </div>
    </div>
  )
}