export default function EventCard({ event }) {
  return (
    <div className="rounded-lg border border-slate-200 bg-white p-4">
      EventCard: {event.name}
    </div>
  )
}
