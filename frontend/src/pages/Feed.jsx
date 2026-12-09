import { useEffect, useState } from 'react'
import JobCard from '../components/JobCard'

export default function Feed({ onOpenJob }) {
  const [matches, setMatches] = useState([])
  const [search, setSearch] = useState('')
  const [onlyRemote, setOnlyRemote] = useState(false)

  useEffect(() => {
    fetch('http://localhost:8080/api/users/1/matches')
      .then((response) => response.json())
      .then((data) => setMatches(data))
  }, [])

  const visible = matches.filter((m) => {
    const text = (m.job.title + ' ' + m.job.companyName).toLowerCase()
    return text.includes(search.toLowerCase()) && (!onlyRemote || m.job.remote)
  })

  return (
    <div>
      <h1 className="text-2xl font-bold text-slate-900">Pentru tine</h1>

      <div className="mt-6 flex items-center gap-4 max-w-2xl">
        <input
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          placeholder="Caută după titlu sau firmă"
          className="flex-1 rounded-lg border border-slate-300 bg-white px-4 py-2"
        />
        <label className="flex items-center gap-2 text-slate-700">
          <input
            type="checkbox"
            checked={onlyRemote}
            onChange={(e) => setOnlyRemote(e.target.checked)}
          />
          Doar remote
        </label>
      </div>

      <div className="mt-6 grid gap-4 max-w-2xl">
        {visible.map((m) => (
          <JobCard
            key={m.job.id}
            job={m.job}
            matchPercent={m.matchPercent}
            onClick={() => onOpenJob(m.job.id)}
          />
        ))}
      </div>
    </div>
  )
}
