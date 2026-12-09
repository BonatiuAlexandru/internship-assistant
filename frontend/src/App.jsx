import { useState } from 'react'
import Feed from './pages/Feed'
import Applications from './pages/Applications'
import AddJob from './pages/AddJob'
import NotificationBell from './components/NotificationBell'

const TABS = [
  { key: 'feed', label: 'Pentru tine' },
  { key: 'applications', label: 'Aplicațiile mele' },
  { key: 'add', label: 'Adaugă anunț' },
]

export default function App() {
  const [page, setPage] = useState('feed')

  return (
    <div className="min-h-screen bg-slate-50">
      <nav className="flex items-center gap-2 bg-white px-8 py-3 shadow">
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

        <div className="ml-auto">
          <NotificationBell />
        </div>
      </nav>

      <main className="p-8">
        {page === 'feed' && <Feed />}
        {page === 'applications' && <Applications />}
        {page === 'add' && <AddJob />}
      </main>
    </div>
  )
}
