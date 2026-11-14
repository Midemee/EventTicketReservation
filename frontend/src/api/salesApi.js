import { request } from './client.js'

export const getSalesSummary = () => request('/api/sales-summary')
