import { useState } from 'react'
import Feed from './pages/Feed'
import Applications from './pages/Applications'

const TABS = [
  { key: 'feed', label: 'Pentru tine' },
  { key: 'applications', label: 'Aplicațiile mele' },
]

export default function App() {
  const [page, setPage] = useState('feed')

  return (
    <div className="min-h-screen bg-slate-50">
      <nav className="bg-white shadow px-8 py-3 flex gap-2">
        {TABS.map((tab) => (
          <button
            key={tab.key}
            onClick={() => setPage(tab.key)}
            className={
              'px-4 py-2 rounded-lg font-medium ' +
              (page === tab.key
                ? 'bg-indigo-600 text-white'
                : 'text-slate-700 hover:bg-slate-100')
            }
          >
            {tab.label}
          </button>
        ))}
      </nav>

      <main className="p-8">
        {page === 'feed' && <Feed />}
        {page === 'applications' && <Applications />}
      </main>
    </div>
  )
}