import { useEffect,useState } from 'react'
import { apiClient } from '../../api/client'

type Session={id:number;bookingId?:number;locationId:number;slotId:number;vehicleId:number;registrationNumber:string;entryAt:string;exitAt?:string;status:string;entryMethod:string;exitMethod?:string;unauthorized:boolean;verificationNote?:string}

export default function OperatorPage(){
 const [sessions,setSessions]=useState<Session[]>([])
 const [error,setError]=useState('')
 const [checkIn,setCheckIn]=useState({locationId:'',slotId:'',registrationNumber:'',qrCode:''})
 const [checkOut,setCheckOut]=useState({registrationNumber:'',qrCode:''})

 async function load(){try{const {data}=await apiClient.get<Session[]>('/parking-sessions/active');setSessions(data)}catch{setError('Unable to load active sessions')}}
 useEffect(()=>{void load()},[])

 async function enter(){setError('');try{await apiClient.post('/parking-sessions/check-in',{locationId:Number(checkIn.locationId),slotId:Number(checkIn.slotId),registrationNumber:checkIn.registrationNumber,qrCode:checkIn.qrCode||undefined});await load()}catch{setError('Vehicle check-in failed')}}
 async function exit(){setError('');try{await apiClient.post('/parking-sessions/check-out',{registrationNumber:checkOut.registrationNumber,qrCode:checkOut.qrCode||undefined});await load()}catch{setError('Vehicle check-out failed')}}

 return <main className="operator-page"><header className="parking-header"><div><span className="eyebrow">Gate operations</span><h1>Vehicle entry and exit</h1></div></header>{error&&<div className="error-banner" role="alert">{error}</div>}<section className="operator-layout"><form className="vehicle-form" onSubmit={e=>{e.preventDefault();void enter()}}><h2>Check in</h2><label>Location ID<input required type="number" value={checkIn.locationId} onChange={e=>setCheckIn({...checkIn,locationId:e.target.value})}/></label><label>Slot ID<input required type="number" value={checkIn.slotId} onChange={e=>setCheckIn({...checkIn,slotId:e.target.value})}/></label><label>Registration number<input required value={checkIn.registrationNumber} onChange={e=>setCheckIn({...checkIn,registrationNumber:e.target.value})}/></label><label>QR / booking reference<input value={checkIn.qrCode} onChange={e=>setCheckIn({...checkIn,qrCode:e.target.value})} placeholder="SPKQR:SPK-..."/></label><button type="submit">Verify and check in</button></form><form className="vehicle-form" onSubmit={e=>{e.preventDefault();void exit()}}><h2>Check out</h2><label>Registration number<input required value={checkOut.registrationNumber} onChange={e=>setCheckOut({...checkOut,registrationNumber:e.target.value})}/></label><label>QR / booking reference<input value={checkOut.qrCode} onChange={e=>setCheckOut({...checkOut,qrCode:e.target.value})}/></label><button type="submit">Verify and check out</button></form><section className="vehicle-list"><h2>Active sessions</h2>{sessions.length===0&&<div className="empty-state">No active parking sessions.</div>}{sessions.map(session=><article className="vehicle-card" key={session.id}><div className="vehicle-icon">{session.unauthorized?'!':'ON'}</div><div><div className="vehicle-title"><strong>{session.registrationNumber}</strong>{session.unauthorized&&<span className="primary-badge unauthorized">Unauthorized</span>}</div><p>Slot {session.slotId} · Location {session.locationId}</p><small>{session.entryMethod} · {new Date(session.entryAt).toLocaleString()}</small></div></article>)}</section></section></main>
}
