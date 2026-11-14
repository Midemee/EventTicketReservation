import { request } from './client.js'

export const getEvents = () => request('/api/events')

export const getEvent = (id) => request(`/api/events/${id}`)

export const createEvent = (data) =>
  request('/api/events', { method: 'POST', body: JSON.stringify(data) })

export const updateEvent = (id, data) =>
  request(`/api/events/${id}`, { method: 'PUT', body: JSON.stringify(data) })

export const deleteEvent = (id) =>
  request(`/api/events/${id}`, { method: 'DELETE' })
