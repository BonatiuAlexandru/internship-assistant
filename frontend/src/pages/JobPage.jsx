import { useEffect, useState } from 'react'

const API = 'http://localhost:8080/api'

export default function JobPage({ jobId, onBack }) {
  const [job, setJob] = useState(null)
  const [application, setApplication] = useState(null)
  const [loadingAi, setLoadingAi] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    fetch(`${API}/jobs/${jobId}`)
      .then((response) => response.json())
      .then((data) => setJob(data))

    // Verificăm dacă ai salvat deja jobul acesta
    fetch(`${API}/users/1/applications`)
      .then((response) => response.json())
      .then((list) => setApplication(list.find((a) => a.jobId === jobId) || null))
  }, [jobId])

  async function save() {
    const response = await fetch(`${API}/users/1/applications`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ jobId }),
    })
    const body = await response.json()
    if (!response.ok) {
      setError(body.error || 'Nu am putut salva jobul')
      return
    }
    setError('')
    setApplication(body)
  }

  async function analyze() {
    setLoadingAi(true)
    setError('')
    try {
      const response = await fetch(`${API}/applications/${application.id}/analyze`, {
        method: 'POST',
      })
      const body = await response.json()
      if (!response.ok) {
        setError(body.error || 'Analiza AI a eșuat')
      } else {
        setApplication(body)
      }
    } catch {
      setError('Nu mă pot conecta la server')
    } finally {
      setLoadingAi(false)
    }
  }

  if (!job) {
    return <p className="text-slate-500">Se încarcă...</p>
  }

  return (
    <div className="max-w-2xl">
      <button onClick={onBack} className="mb-4 text-indigo-600 hover:underline">
        ← Înapoi
      </button>

      <h1 className="text-2xl font-bold text-slate-900">{job.title}</h1>
      <p className="mt-1 text-slate-600">
        {job.companyName}
        {job.location ? ` · ${job.location}` : ''}
        {job.remote ? ' · Remote' : ''}
        {job.level ? ` · ${job.level}` : ''}
      </p>
      {job.deadline && (
        <p className="mt-1 text-sm text-slate-500">Termen limită: {job.deadline}</p>
      )}

      <div className="mt-4 flex flex-wrap gap-2">
        {job.skills.map((skill) => (
          <span
            key={skill}
            className="rounded-full bg-slate-200 px-3 py-1 text-sm text-slate-700"
          >
            {skill}
          </span>
        ))}
      </div>

      <p className="mt-6 whitespace-pre-line text-slate-700">{job.description}</p>

      {job.url && (
        <a
          href={job.url}
          target="_blank"
          rel="noreferrer"
          className="mt-4 inline-block text-indigo-600 hover:underline"
        >
          Vezi anunțul original
        </a>
      )}

      {error && (
        <p className="mt-4 rounded-lg bg-red-100 px-4 py-2 text-red-700">{error}</p>
      )}

      <div className="mt-6 flex items-center gap-3">
        {!application && (
          <button
            onClick={save}
            className="rounded-lg bg-indigo-600 px-5 py-2 font-medium text-white hover:bg-indigo-700"
          >
            Salvează în aplicațiile mele
          </button>
        )}

        {application && (
          <>
            <span className="rounded-full bg-emerald-100 px-3 py-1 text-sm font-medium text-emerald-700">
              Salvat · {application.stage}
            </span>
            <button
              onClick={analyze}
              disabled={loadingAi}
              className="rounded-lg bg-indigo-600 px-5 py-2 font-medium text-white hover:bg-indigo-700 disabled:cursor-not-allowed disabled:opacity-50"
            >
              {loadingAi ? 'AI-ul analizează...' : 'Analizează cu AI'}
            </button>
          </>
        )}
      </div>

      {application && application.aiAnalysis && (
        <div className="mt-6 rounded-xl bg-white p-5 shadow">
          <h2 className="font-semibold text-slate-900">
            Analiză AI · scor {application.matchScore}
          </h2>
          <p className="mt-2 whitespace-pre-line text-slate-700">
            {application.aiAnalysis}
          </p>
        </div>
      )}
    </div>
  )
}
