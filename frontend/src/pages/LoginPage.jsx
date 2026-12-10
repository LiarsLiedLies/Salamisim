import { useState } from 'react'
import { GoogleLogin } from '@react-oauth/google'
import { api } from '../api'

function LoginPage({ onLogin }) {
  const [error, setError] = useState('')

  async function handleSuccess(response) {
    try {
      const user = await api('/api/auth/google', {
        method: 'POST',
        body: JSON.stringify({ credential: response.credential }),
      })
      onLogin(user)
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <div className="login-page">
      <h1>Salamisim</h1>
      <p className="subtitle">Pinoy Memories</p>
      <p>Pin your stories to the places you remember.</p>
      <div className="google-button">
        <GoogleLogin onSuccess={handleSuccess} onError={() => setError('Google sign in failed')} />
      </div>
      {error && <p className="error">{error}</p>}
    </div>
  )
}

export default LoginPage
