import { useParams } from 'react-router-dom'

export default function ReservePage() {
  const { id } = useParams()
  return <h1 className="text-2xl font-bold">Reserve tickets for event {id}</h1>
}
