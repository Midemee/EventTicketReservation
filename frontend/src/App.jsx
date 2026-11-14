import { Route, Routes } from 'react-router-dom'
import Navbar from './components/Navbar.jsx'
import EventsPage from './pages/EventsPage.jsx'
import ReservePage from './pages/ReservePage.jsx'
import SalesSummaryPage from './pages/SalesSummaryPage.jsx'
import NotFoundPage from './pages/NotFoundPage.jsx'

export default function App() {
  return (
    <>
      <Navbar />
      <main className="mx-auto max-w-5xl px-4 py-8">
        <Routes>
          <Route path="/" element={<EventsPage />} />
          <Route path="/events/:id/reserve" element={<ReservePage />} />
          <Route path="/sales" element={<SalesSummaryPage />} />
          <Route path="*" element={<NotFoundPage />} />
        </Routes>
      </main>
    </>
  )
}