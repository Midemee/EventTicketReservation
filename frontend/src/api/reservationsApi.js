import { request } from './client.js'

export const reserveTickets = (eventId, data) =>
  request(`/api/events/${eventId}/reservations`, {
    method: 'POST',
    body: JSON.stringify(data),
  })

export const cancelReservation = (id) =>
  request(`/api/reservations/${id}/cancel`, { method: 'PATCH' })
