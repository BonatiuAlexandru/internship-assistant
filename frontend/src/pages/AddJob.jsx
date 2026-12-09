import { useState } from 'react'
import JobCard from '../components/JobCard'

const API = 'http://localhost:8080/api'

export default function AddJob() {
  const [text, setText] = useState('')
  const [loading, setLoading] = useState(false)
  const [created, setCreated] = useState(null)
  const [error, setError] = useState('')

  async function submit() {
    setLoading(true)
    setError('')
    setCreated(null)

    try {
      const response = await fetch(`${API}/jobs/extract`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ text }),
      })
      const body = await response.json()

      if (!response.ok) {
        setError(body.error || 'AI-ul nu a putut citi anunțul')
      } else {
        setCreated(body)
        setText('')
      }
    } catch {
      setError('Nu mă pot conecta la server')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="max-w-2xl">
      <h1 className="text-2xl font-bold text-slate-900">Adaugă anunț</h1>
      <p className="mt-2 text-slate-600">
        Lipește textul unui anunț de job. AI-ul îi extrage titlul, firma, orașul
        și skill-urile, iar jobul apare automat în lista ta.
      </p>

      <textarea
        value={text}
        onChange={(e) => setText(e.target.value)}
        placeholder="Lipește aici anunțul..."
        className="mt-4 h-48 w-full rounded-lg border border-slate-300 bg-white p-4"
      />

      <button
        onClick={submit}
        disabled={loading || text.trim() === ''}
        className="mt-3 rounded-lg bg-indigo-600 px-5 py-2 font-medium text-white hover:bg-indigo-700 disabled:cursor-not-allowed disabled:opacity-50"
      >
        {loading ? 'AI-ul citește anunțul...' : 'Extrage cu AI'}
      </button>

      {error && (
        <p className="mt-4 rounded-lg bg-red-100 px-4 py-2 text-red-700">{error}</p>
      )}

      {created && (
        <div className="mt-6">
          <p className="mb-2 font-medium text-emerald-700">Job adăugat:</p>
          <JobCard job={created} />
        </div>
      )}
    </div>
  )
}
