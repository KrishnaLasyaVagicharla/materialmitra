import { useState } from 'react'

export default function PasswordInput({ id, name, value, onChange, required }) {
  const [show, setShow] = useState(false)

  return (
    <div className="input-group">
      <input
        id={id}
        name={name}
        type={show ? 'text' : 'password'}
        className="form-control"
        value={value}
        onChange={onChange}
        required={required}
      />
      <button
        type="button"
        className="btn btn-outline-secondary"
        onClick={() => setShow(!show)}
        aria-label={show ? 'Hide password' : 'Show password'}
      >
        {show ? 'Hide' : 'Show'}
      </button>
    </div>
  )
}