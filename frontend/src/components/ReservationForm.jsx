import { useState } from 'react'

const inputClass =
  'mt-1 w-full rounded-md border border-slate-300 px-3 py-2 focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500'

function FieldError({ message }) {
  return message ? <p className="mt-1 text-sm text-red-600">{message}</p> : null
}

export default function ReservationForm({ maxTickets, submitting, fieldErrors, onSubmit }) {
  const [customerName, setCustomerName] = useState('')
  const [email, setEmail] = useState('')
  const [numberOfTickets, setNumberOfTickets] = useState(1)

  const handleSubmit = (e) => {
    e.preventDefault()
    onSubmit({ customerName, email, numberOfTickets })
  }

  const ticketOptions = Array.from({ length: maxTickets }, (_, i) => i + 1)

  return (
    <form onSubmit={handleSubmit} noValidate className="space-y-4 rounded-lg border border-slate-200 bg-white p-5">
      <div>
        <label htmlFor="customerName" className="block text-sm font-medium">Name</label>
        <input
          id="customerName"
          value={customerName}
          onChange={(e) => setCustomerName(e.target.value)}
          className={inputClass}
        />
        <FieldError message={fieldErrors.customerName} />
      </div>

      <div>
        <label htmlFor="email" className="block text-sm font-medium">Email</label>
        <input
          id="email"
          type="email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          className={inputClass}
        />
        <FieldError message={fieldErrors.email} />
      </div>

      <div>
        <label htmlFor="numberOfTickets" className="block text-sm font-medium">Tickets</label>
        <select
          id="numberOfTickets"
          value={numberOfTickets}
          onChange={(e) => setNumberOfTickets(Number(e.target.value))}
          className={inputClass}
        >
          {ticketOptions.map((n) => (
            <option key={n} value={n}>{n}</option>
          ))}
        </select>
        <FieldError message={fieldErrors.numberOfTickets} />
      </div>

      <button
        type="submit"
        disabled={submitting}
        className="w-full rounded-md bg-indigo-600 px-4 py-2 font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
      >
        {submitting ? 'Reserving...' : 'Reserve'}
      </button>
    </form>
  )
}
