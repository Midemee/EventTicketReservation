import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { getEvent } from '../api/eventsApi.js'
import { reserveTickets } from '../api/reservationsApi.js'
import ErrorMessage from '../components/ErrorMessage.jsx'
import ReservationForm from '../components/ReservationForm.jsx'
import Spinner from '../components/Spinner.jsx'
import { formatDate, formatPrice } from '../utils/format.js'

const MAX_TICKETS_PER_RESERVATION = 5

export default function ReservePage() {
  const { id } = useParams()
  const [event, setEvent] = useState(null)
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState(null)
  const [submitting, setSubmitting] = useState(false)
  const [submitError, setSubmitError] = useState(null)
  const [reservation, setReservation] = useState(null)

  const loadEvent = () => {
    getEvent(id)
      .then(setEvent)
      .catch(setLoadError)
      .finally(() => setLoading(false))
  }

  const retry = () => {
    setLoading(true)
    setLoadError(null)
    loadEvent()
  }

  useEffect(loadEvent, [id])

  const handleSubmit = (form) => {
    setSubmitting(true)
    setSubmitError(null)
    reserveTickets(id, form)
      .then((result) => {
        setReservation(result)
        loadEvent()
      })
      .catch(setSubmitError)
      .finally(() => setSubmitting(false))
  }

  if (loading) return <Spinner label="Loading event..." />
  if (loadError) return <ErrorMessage message={loadError.message} onRetry={retry} />

  const canReserve = !event.past && event.seatsLeft > 0

  return (
    <div className="mx-auto max-w-lg space-y-6">
      <Link to="/" className="text-sm text-indigo-600 hover:underline">&larr; Back to events</Link>

      <div>
        <h1 className="text-2xl font-bold">{event.name}</h1>
        <p className="text-slate-600">{event.venue} &middot; {formatDate(event.eventDate)}</p>
        <p className="mt-2 text-sm">
          {formatPrice(event.ticketPrice)} per ticket &middot; {event.seatsLeft} of {event.capacity} seats left
        </p>
      </div>

      {reservation && (
        <div className="rounded-md border border-green-200 bg-green-50 p-4 text-green-800">
          <p className="font-medium">Reservation confirmed (#{reservation.id})</p>
          <p className="text-sm">
            {reservation.numberOfTickets} ticket(s) for {reservation.customerName}, total{' '}
            {formatPrice(reservation.totalAmount)}
          </p>
          <button onClick={() => setReservation(null)} className="mt-2 text-sm font-medium underline">
            Make another reservation
          </button>
        </div>
      )}

      {!reservation && !canReserve && (
        <p className="rounded-md bg-slate-100 p-4 text-slate-600">
          {event.past ? 'This event has already taken place.' : 'This event is sold out.'}
        </p>
      )}

      {!reservation && canReserve && (
        <>
          {submitError && <ErrorMessage message={submitError.message} />}
          <ReservationForm
            maxTickets={Math.min(MAX_TICKETS_PER_RESERVATION, event.seatsLeft)}
            submitting={submitting}
            fieldErrors={submitError?.fieldErrors ?? {}}
            onSubmit={handleSubmit}
          />
        </>
      )}
    </div>
  )
}
