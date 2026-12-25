import { useEffect, useState } from 'react'
import { apiClient } from '../../api/client'

type Booking={id:number;bookingReference:string;slotId:number;status:string;entryAt:string;exitAt:string;estimatedAmount?:number;qrCode?:string}
type Hold={id:number;slotId:number;entryAt:string;exitAt:string;expiresAt:string;status:string}

export default function BookingPage(){
 const [bookings,setBookings]=useState<Booking[]>([])
 const [hold,setHold]=useState<Hold|null>(null)
 const [error,setError]=useState('')
 const [form,setForm]=useState({locationId:'',slotId:'',vehicleId:'',entryAt:'',exitAt:''})

 async function load(){try{const {data}=await apiClient.get<Booking[]>('/bookings/me');setBookings(data)}catch{setError('Unable to load booking history')}}
 useEffect(()=>{void load()},[])

 async function createHold(){setError('');try{const payload={locationId:Number(form.locationId),slotId:Number(form.slotId),vehicleId:Number(form.vehicleId),entryAt:new Date(form.entryAt).toISOString(),exitAt:new Date(form.exitAt).toISOString(),idempotencyKey:crypto.randomUUID()};const {data}=await apiClient.post<Hold>('/bookings/holds',payload);setHold(data)}catch{setError('Unable to create reservation hold')}}
 async function confirm(){if(!hold)return;try{await apiClient.post('/bookings/confirm',{holdId:hold.id,idempotencyKey:crypto.randomUUID()});setHold(null);await load()}catch{setError('Unable to confirm booking')}}
 async function cancel(id:number){try{await apiClient.post(`/bookings/${id}/cancel`,{reason:'Cancelled by customer'});await load()}catch{setError('Unable to cancel booking')}}

 return <main className="booking-page"><header className="parking-header"><div><span className="eyebrow">Reservations</span><h1>My bookings</h1></div></header>{error&&<div className="error-banner" role="alert">{error}</div>}<section className="booking-layout"><form className="vehicle-form" onSubmit={(e)=>{e.preventDefault();void createHold()}}><h2>Reserve a slot</h2><label>Location ID<input required type="number" value={form.locationId} onChange={e=>setForm({...form,locationId:e.target.value})}/></label><label>Slot ID<input required type="number" value={form.slotId} onChange={e=>setForm({...form,slotId:e.target.value})}/></label><label>Vehicle ID<input required type="number" value={form.vehicleId} onChange={e=>setForm({...form,vehicleId:e.target.value})}/></label><label>Entry<input required type="datetime-local" value={form.entryAt} onChange={e=>setForm({...form,entryAt:e.target.value})}/></label><label>Exit<input required type="datetime-local" value={form.exitAt} onChange={e=>setForm({...form,exitAt:e.target.value})}/></label><button type="submit">Create 10-minute hold</button>{hold&&<button type="button" onClick={()=>void confirm()}>Confirm hold {hold.id}</button>}</form><section className="vehicle-list"><h2>Booking history</h2>{bookings.length===0&&<div className="empty-state">No bookings yet.</div>}{bookings.map(b=><article className="vehicle-card" key={b.id}><div className="vehicle-icon">SP</div><div><div className="vehicle-title"><strong>{b.bookingReference}</strong><span className="primary-badge">{b.status}</span></div><p>Slot {b.slotId}</p><small>{new Date(b.entryAt).toLocaleString()} — {new Date(b.exitAt).toLocaleString()}</small></div>{['PENDING','CONFIRMED'].includes(b.status)&&<button className="remove-button" onClick={()=>void cancel(b.id)}>Cancel</button>}</article>)}</section></section></main>
}
