import { useEffect, useState } from 'react'

const STAGES = [
  { key: 'SAVED', label: 'Salvate' },
  { key: 'APPLIED', label: 'Aplicat' },
  { key: 'INTERVIEW', label: 'Interviu' },
  { key: 'OFFER', label: 'Ofertă' },
  { key: 'REJECTED', label: 'Respins' },
]

export default function Applications() {
  const [applications, setApplications] = useState([])

  useEffect(() => {
    fetch('http://localhost:8080/api/users/1/applications')
      .then((response) => response.json())
      .then((data) => setApplications(data))
  }, [])

  return (
    <div>
      <h1 className="text-2xl font-bold text-slate-900">Aplicațiile mele</h1>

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
                  </div>
                ))}
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}