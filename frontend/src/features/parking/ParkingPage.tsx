import { useEffect, useState } from 'react'
import { apiClient } from '../../api/client'

type Location = {
  id: number
  name: string
  city: string
  status: string
  totalCapacity: number
  availableCapacity: number
}

type Slot = {
  id: number
  slotNumber: string
  slotType: string
  status: string
  pricingCategory: string
}

export default function ParkingPage() {
  const [locations, setLocations] = useState<Location[]>([])
  const [slots, setSlots] = useState<Slot[]>([])
  const [city, setCity] = useState('')
  const [error, setError] = useState('')

  async function loadLocations() {
    setError('')
    try {
      const { data } = await apiClient.get('/parking-locations', { params: { city: city || undefined, size: 20 } })
      setLocations(data.content ?? [])
    } catch {
      setError('Unable to load parking locations')
    }
  }

  async function loadSlots(locationId: number) {
    setError('')
    try {
      const { data } = await apiClient.get<Slot[]>('/slots', { params: { locationId } })
      setSlots(data)
    } catch {
      setError('Unable to load parking slots')
    }
  }

  useEffect(() => { void loadLocations() }, [])

  return (
    <main className="parking-page">
      <header className="parking-header">
        <div><span className="eyebrow">Operations</span><h1>Parking locations</h1></div>
        <div className="parking-search"><input value={city} onChange={(event) => setCity(event.target.value)} placeholder="Search by city" /><button onClick={loadLocations}>Search</button></div>
      </header>
      {error && <div className="error-banner" role="alert">{error}</div>}
      <section className="parking-grid">
        {locations.map((location) => (
          <button className="location-card" key={location.id} onClick={() => void loadSlots(location.id)}>
            <span className={`status-dot ${location.status.toLowerCase()}`} />
            <strong>{location.name}</strong>
            <span>{location.city}</span>
            <div><b>{location.availableCapacity}</b> / {location.totalCapacity} available</div>
          </button>
        ))}
        {locations.length === 0 && <div className="empty-state">No parking locations found.</div>}
      </section>
      {slots.length > 0 && (
        <section className="slot-panel">
          <h2>Slots</h2>
          <div className="slot-grid">{slots.map((slot) => <div className={`slot ${slot.status.toLowerCase()}`} key={slot.id}><b>{slot.slotNumber}</b><span>{slot.slotType}</span><small>{slot.status}</small></div>)}</div>
        </section>
      )}
    </main>
  )
}
