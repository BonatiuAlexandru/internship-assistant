import { useEffect, useState } from 'react'

const API = 'http://localhost:8080/api'

const STAGES = [
  { key: 'SAVED', label: 'Salvate' },
  { key: 'APPLIED', label: 'Aplicat' },
  { key: 'INTERVIEW', label: 'Interviu' },
  { key: 'OFFER', label: 'Ofertă' },
  { key: 'REJECTED', label: 'Respins' },
]

// Același "automat cu stări" ca în backend: ce etape pot urma după fiecare etapă.
const NEXT = {
  SAVED: ['APPLIED', 'REJECTED'],
  APPLIED: ['INTERVIEW', 'REJECTED'],
  INTERVIEW: ['OFFER', 'REJECTED'],
  OFFER: [],
  REJECTED: [],
}

const LABELS = Object.fromEntries(STAGES.map((s) => [s.key, s.label]))

const fetchApplications = () =>
  fetch(`${API}/users/1/applications`).then((response) => response.json())

export default function Applications() {
  const [applications, setApplications] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    fetchApplications().then((data) => setApplications(data))
  }, [])

  async function changeStage(id, stage) {
    const response = await fetch(`${API}/applications/${id}/stage`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ stage }),
    })

    if (!response.ok) {
      const body = await response.json()
      setError(body.error || 'Ceva nu a mers')
      return
    }

    setError('')
    setApplications(await fetchApplications())
  }

  return (
    <div>
      <h1 className="text-2xl font-bold text-slate-900">Aplicațiile mele</h1>

      {error && (
        <p className="mt-4 rounded-lg bg-red-100 px-4 py-2 text-red-700">{error}</p>
      )}

      <div className="mt-6 grid grid-cols-5 gap-4">
        {STAGES.map((stage) => (
          <div key={stage.key} className="bg-slate-100 rounded-xl p-3">
            <h2 className="font-semibold text-slate-700 mb-3">{stage.label}</h2>
            <div className="grid gap-3">
              {applications
                .filter((a) => a.stage === stage.key)
                .map((a) => (
                  <div key={a.id} className="bg-white rounded-lg shadow p-3">
                    <p className="font-medium text-slate-900">{a.jobTitle}</p>
                    <p className="text-sm text-slate-600">{a.companyName}</p>
                    {a.matchScore != null && (
                      <p className="mt-2 text-xs font-semibold text-emerald-700">
                        Scor AI: {a.matchScore}
                      </p>
                    )}
                    <div className="mt-3 flex flex-wrap gap-2">
                      {NEXT[a.stage].map((next) => (
                        <button
                          key={next}
                          onClick={() => changeStage(a.id, next)}
                          className="rounded-md bg-indigo-50 px-2 py-1 text-xs font-medium text-indigo-700 hover:bg-indigo-100"
                        >
                          → {LABELS[next]}
                        </button>
                      ))}
                    </div>
                  </div>
                ))}
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}