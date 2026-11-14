import { NavLink } from 'react-router-dom'

const linkClass = ({ isActive }) =>
  `rounded-md px-3 py-2 text-sm font-medium ${
    isActive ? 'bg-indigo-600 text-white' : 'text-slate-600 hover:bg-slate-100'
  }`

export default function Navbar() {
  return (
    <header className="border-b border-slate-200 bg-white">
      <nav className="mx-auto flex max-w-5xl items-center justify-between px-4 py-3">
        <span className="text-lg font-semibold text-indigo-600">Event Tickets</span>
        <div className="flex gap-2">
          <NavLink to="/" end className={linkClass}>
            Events
          </NavLink>
          <NavLink to="/sales" className={linkClass}>
            Sales Summary
          </NavLink>
        </div>
      </nav>
    </header>
  )
}
