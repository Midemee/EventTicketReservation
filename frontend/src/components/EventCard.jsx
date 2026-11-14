import { Link } from 'react-router-dom'
import { formatDate, formatPrice } from '../utils/format.js'

export default function EventCard({ event }) {
  const soldOut = event.seatsLeft === 0
  const canReserve = !event.past && !soldOut
  const badge = event.past ? 'Past' : soldOut ? 'Sold out' : null

  return (
    <div className="flex flex-col rounded-lg border border-slate-200 bg-white p-5 shadow-sm">
      <div className="flex items-start justify-between gap-2">
        <h2 className="text-lg font-semibold">{event.name}</h2>
        {badge && (
          <span className="shrink-0 rounded-full bg-slate-100 px-2 py-0.5 text-xs font-medium text-slate-600">
            {badge}
          </span>
        )}
      </div>
      <p className="mt-1 text-sm text-slate-600">{event.venue}</p>
      <p className="text-sm text-slate-600">{formatDate(event.eventDate)}</p>

      <div className="mt-auto pt-4">
        <div className="flex items-center justify-between text-sm">
          <span className="font-medium">{formatPrice(event.ticketPrice)}</span>
          <span className="text-slate-600">
            {event.seatsLeft} of {event.capacity} seats left
          </span>
        </div>
        {canReserve ? (
          <Link
            to={`/events/${event.id}/reserve`}
            className="mt-3 block rounded-md bg-indigo-600 px-4 py-2 text-center text-sm font-medium text-white hover:bg-indigo-700"
          >
            Reserve
          </Link>
        ) : (
          <span className="mt-3 block rounded-md bg-slate-100 px-4 py-2 text-center text-sm text-slate-400">
            Not available
          </span>
        )}
      </div>
    </div>
  )
}
