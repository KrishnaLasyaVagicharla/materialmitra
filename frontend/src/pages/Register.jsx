import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import api from '../api/axios'
import PasswordInput from '../components/PasswordInput'

export default function Register() {
  const [form, setForm] = useState({ name: '', email: '', password: '', role: 'BUYER' })
  const [error, setError] = useState('')
  const [fieldErrors, setFieldErrors] = useState({})
  const navigate = useNavigate()

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setFieldErrors({})
    try {
      const res = await api.post('/auth/register', form)
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('user', JSON.stringify(res.data))
      navigate('/dashboard')
    } catch (err) {
      const data = err.response?.data
      setFieldErrors(data?.fieldErrors || {})
      setError(data?.message || 'Could not reach the server')
    }
  }

  return (
    <div className="container" style={{ maxWidth: 420, marginTop: 60 }}>
      <h2 className="mb-1">Create an account</h2>
      <p className="text-muted">Join MaterialMitra</p>
      <form onSubmit={handleSubmit}>
        <div className="mb-3">
          <label htmlFor="name" className="form-label">Name / organization</label>
          <input id="name" name="name" className="form-control" value={form.name}
                 onChange={change} required />
          {fieldErrors.name && <div className="text-danger small">{fieldErrors.name}</div>}
        </div>
        <div className="mb-3">
          <label htmlFor="email" className="form-label">Email</label>
          <input id="email" name="email" type="email" className="form-control"
                 value={form.email} onChange={change} required />
          {fieldErrors.email && <div className="text-danger small">{fieldErrors.email}</div>}
        </div>
        <div className="mb-3">
          <label htmlFor="password" className="form-label">Password (8+ characters)</label>
                    <PasswordInput id="password" name="password" value={form.password}
                         onChange={change} required />
          {fieldErrors.password && <div className="text-danger small">{fieldErrors.password}</div>}
        </div>
        <div className="mb-3">
          <label htmlFor="role" className="form-label">I want to</label>
          <select id="role" name="role" className="form-select" value={form.role} onChange={change}>
            <option value="BUYER">Find materials (Buyer)</option>
            <option value="SUPPLIER">List materials (Supplier)</option>
          </select>
        </div>
        {error && <div className="alert alert-danger">{error}</div>}
        <button type="submit" className="btn btn-primary w-100">Register</button>
      </form>
      <p className="mt-3">Already registered? <Link to="/login">Log in</Link></p>
    </div>
  )
}