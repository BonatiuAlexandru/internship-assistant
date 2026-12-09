export default function JobCard({ job, matchPercent, onClick }) {
  return (
    <div
      onClick={onClick}
      className={
        'bg-white rounded-xl shadow p-5 flex items-start justify-between ' +
        (onClick ? 'cursor-pointer hover:shadow-md' : '')
      }
    >
      <div>
        <h2 className="text-lg font-semibold text-slate-900">{job.title}</h2>
        <p className="text-slate-600">
          {job.companyName}
          {job.location ? ` · ${job.location}` : ''}
          {job.remote ? ' · Remote' : ''}
        </p>
      </div>
      {matchPercent !== undefined && (
        <span className="bg-emerald-100 text-emerald-700 text-sm font-semibold px-3 py-1 rounded-full">
          {Math.round(matchPercent)}%
        </span>
      )}
    </div>
  )
}
