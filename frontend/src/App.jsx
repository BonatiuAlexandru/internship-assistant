import { useEffect, useState } from 'react'
import JobCard from './components/JobCard'

export default function App() {
  const [matches, setMatches] = useState([])

  useEffect(() => {
    fetch('http://localhost:8080/api/users/1/matches')
      .then((response) => response.json())
      .then((data) => setMatches(data))
  }, [])

  return (
    <div className="min-h-screen bg-slate-50 p-8">
      <h1 className="text-2xl font-bold text-slate-900">Pentru tine</h1>
      <div className="mt-6 grid gap-4 max-w-2xl">
        {matches.map((m) => (
          <JobCard key={m.job.id} job={m.job} matchPercent={m.matchPercent} />
        ))}
      </div>
    </div>
  )
}