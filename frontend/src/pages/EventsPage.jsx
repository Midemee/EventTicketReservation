import { useEffect, useState } from 'react'
import { getEvents } from '../api/eventsApi.js'
import EventCard from '../components/EventCard.jsx'
import ErrorMessage from '../components/ErrorMessage.jsx'
import Spinner from '../components/Spinner.jsx'

export default function EventsPage() {
  const [events, setEvents] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  const loadEvents = () => {
    getEvents()
      .then(setEvents)
      .catch(setError)
      .finally(() => setLoading(false))
  }

  const retry = () => {
    setLoading(true)
    setError(null)
    loadEvents()
  }

  useEffect(loadEvents, [])

  return (
    <div>
      <h1 className="mb-6 text-2xl font-bold">Upcoming Events</h1>

      {loading && <Spinner label="Loading events..." />}

      {!loading && error && <ErrorMessage message={error.message} onRetry={retry} />}

      {!loading && !error && events.length === 0 && (
        <p className="py-12 text-center text-slate-500">No events yet.</p>
      )}

      {!loading && !error && events.length > 0 && (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {events.map((event) => (
            <EventCard key={event.id} event={event} />
          ))}
        </div>
      )}
    </div>
  )
}
