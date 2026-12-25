import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { apiClient } from '../../api/client'
import { useAuthStore } from '../../store/authStore'

type CountState = { vehicles: number; bookings: number; payments: number; notifications: number }

export default function DashboardPage() {
  const { user } = useAuthStore()
  const [counts, setCounts] = useState<CountState>({ vehicles: 0, bookings: 0, payments: 0, notifications: 0 })
  const [loading, setLoading] = useState(true)
  useEffect(() => {
    Promise.allSettled([
      apiClient.get('/vehicles/me'),
      apiClient.get('/bookings/me'),
      apiClient.get('/payments/me'),
      apiClient.get('/notifications/me'),
    ]).then(results => {
      const values = results.map(result => (result.status === 'fulfilled' ? result.value.data : []))
      setCounts({
        vehicles: Array.isArray(values[0]) ? values[0].length : 0,
        bookings: Array.isArray(values[1]) ? values[1].length : 0,
        payments: Array.isArray(values[2]) ? values[2].length : 0,
        notifications: Array.isArray(values[3]) ? values[3].length : 0,
      })
    }).finally(() => setLoading(false))
  }, [])
  return (
    <main className="customer-dashboard">
      <section className="welcome-panel">
        <div>
          <span className="eyebrow">Overview</span>
          <h1>Welcome back, {user?.fullName}</h1>
          <p>Monitor your parking, vehicles, payments, and alerts.</p>
        </div>
        <div className="welcome-date">
          {new Intl.DateTimeFormat('en', { weekday: 'long', month: 'long', day: 'numeric' }).format(new Date())}
        </div>
      </section>
      <section className="summary-grid">
        { [
          { label: 'Vehicles', count: counts.vehicles, path: '/vehicles', description: 'Register and manage vehicles' },
          { label: 'Bookings', count: counts.bookings, path: '/bookings', description: 'View reservation activity' },
          { label: 'Payments', count: counts.payments, path: '/payments', description: 'Review payments and invoices' },
          { label: 'Notifications', count: counts.notifications, path: '/notifications', description: 'Check recent updates' },
        ].map(({ label, count, path, description }) => (
          <Link className="summary-card" key={path} to={path}>
            <span className="summary-label">{label}</span>
            <strong>{loading ? '—' : String(count)}</strong>
            <p>{description}</p>
            <span className="summary-arrow">→</span>
          </Link>
        ))}
      </section>
      <section className="quick-actions">
        <h2>Quick actions</h2>
        <div>
          <Link to="/bookings">Reserve parking</Link>
          <Link to="/vehicles">Add vehicle</Link>
          <Link to="/payments">Make payment</Link>
        </div>
      </section>
    </main>
  )
}
