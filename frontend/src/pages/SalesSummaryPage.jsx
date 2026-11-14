import { useEffect, useState } from 'react'
import { getSalesSummary } from '../api/salesApi.js'
import ErrorMessage from '../components/ErrorMessage.jsx'
import Spinner from '../components/Spinner.jsx'
import { formatDate, formatPrice } from '../utils/format.js'

export default function SalesSummaryPage() {
  const [summaries, setSummaries] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  const loadSummary = () => {
    getSalesSummary()
      .then(setSummaries)
      .catch(setError)
      .finally(() => setLoading(false))
  }

  const retry = () => {
    setLoading(true)
    setError(null)
    loadSummary()
  }

  useEffect(loadSummary, [])

  const totalTickets = summaries.reduce((sum, s) => sum + s.ticketsSold, 0)
  const totalRevenue = summaries.reduce((sum, s) => sum + Number(s.revenue), 0)

  return (
    <div>
      <h1 className="mb-6 text-2xl font-bold">Sales Summary</h1>

      {loading && <Spinner label="Loading sales..." />}

      {!loading && error && <ErrorMessage message={error.message} onRetry={retry} />}

      {!loading && !error && summaries.length === 0 && (
        <p className="py-12 text-center text-slate-500">No sales yet.</p>
      )}

      {!loading && !error && summaries.length > 0 && (
        <div className="overflow-x-auto rounded-lg border border-slate-200 bg-white">
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-50 text-slate-600">
              <tr>
                <th className="px-4 py-3 font-medium">Event</th>
                <th className="px-4 py-3 text-right font-medium">Tickets sold</th>
                <th className="px-4 py-3 text-right font-medium">Revenue</th>
                <th className="px-4 py-3 font-medium">Last updated</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {summaries.map((s) => (
                <tr key={s.eventId}>
                  <td className="px-4 py-3">{s.eventName}</td>
                  <td className="px-4 py-3 text-right">{s.ticketsSold}</td>
                  <td className="px-4 py-3 text-right">{formatPrice(s.revenue)}</td>
                  <td className="px-4 py-3 text-slate-500">{formatDate(s.updatedAt)}</td>
                </tr>
              ))}
            </tbody>
            <tfoot className="border-t border-slate-200 font-semibold">
              <tr>
                <td className="px-4 py-3">Total</td>
                <td className="px-4 py-3 text-right">{totalTickets}</td>
                <td className="px-4 py-3 text-right">{formatPrice(totalRevenue)}</td>
                <td />
              </tr>
            </tfoot>
          </table>
        </div>
      )}
    </div>
  )
}
