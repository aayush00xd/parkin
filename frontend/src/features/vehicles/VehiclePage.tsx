import { useEffect, useState } from 'react'
import { apiClient } from '../../api/client'

type Vehicle = { id:number; registrationNumber:string; registrationCountry?:string; nickname?:string; vehicleType:string; model?:string; color?:string; status:string; primary:boolean }

const vehicleTypes=['TWO_WHEELER','FOUR_WHEELER','SUV','ELECTRIC','ACCESSIBLE']

export default function VehiclePage(){
  const [vehicles,setVehicles]=useState<Vehicle[]>([])
  const [loading,setLoading]=useState(true)
  const [error,setError]=useState('')
  const [form,setForm]=useState({registrationNumber:'',registrationCountry:'India',nickname:'',vehicleType:'FOUR_WHEELER',model:'',color:'',primary:false})

  async function load(){setLoading(true);setError('');try{const {data}=await apiClient.get<Vehicle[]>('/vehicles/me');setVehicles(data)}catch{setError('Unable to load your vehicles')}finally{setLoading(false)}}
  useEffect(()=>{void load()},[])

  async function addVehicle(){setError('');try{await apiClient.post('/vehicles',form);setForm({registrationNumber:'',registrationCountry:'India',nickname:'',vehicleType:'FOUR_WHEELER',model:'',color:'',primary:false});await load()}catch{setError('Unable to register vehicle')}}
  async function removeVehicle(id:number){if(!window.confirm('Remove this vehicle?'))return;try{await apiClient.delete(`/vehicles/${id}`);await load()}catch{setError('Unable to remove vehicle')}}

  return <main className="vehicle-page">
    <header className="parking-header"><div><span className="eyebrow">Garage</span><h1>My vehicles</h1></div></header>
    {error&&<div className="error-banner" role="alert">{error}</div>}
    <section className="vehicle-layout">
      <form className="vehicle-form" onSubmit={(event)=>{event.preventDefault();void addVehicle()}}>
        <h2>Register vehicle</h2>
        <label>Registration number<input required pattern="[A-Za-z0-9 -]+" value={form.registrationNumber} onChange={(e)=>setForm({...form,registrationNumber:e.target.value})} placeholder="KA 01 AB 1234" /></label>
        <label>Nickname<input value={form.nickname} onChange={(e)=>setForm({...form,nickname:e.target.value})} placeholder="Daily car" /></label>
        <label>Vehicle type<select value={form.vehicleType} onChange={(e)=>setForm({...form,vehicleType:e.target.value})}>{vehicleTypes.map(type=><option key={type}>{type}</option>)}</select></label>
        <label>Model<input value={form.model} onChange={(e)=>setForm({...form,model:e.target.value})} placeholder="Model" /></label>
        <label>Color<input value={form.color} onChange={(e)=>setForm({...form,color:e.target.value})} placeholder="Color" /></label>
        <label className="checkbox-row"><input type="checkbox" checked={form.primary} onChange={(e)=>setForm({...form,primary:e.target.checked})} /> Set as primary</label>
        <button type="submit">Register vehicle</button>
      </form>
      <section className="vehicle-list">
        <h2>Registered vehicles</h2>
        {loading&&<div className="empty-state">Loading vehicles…</div>}
        {!loading&&vehicles.length===0&&<div className="empty-state">No vehicles registered yet.</div>}
        {vehicles.map(vehicle=><article className="vehicle-card" key={vehicle.id}><div className="vehicle-icon">{vehicle.vehicleType==='TWO_WHEELER'?'2W':'VW'}</div><div><div className="vehicle-title"><strong>{vehicle.registrationNumber}</strong>{vehicle.primary&&<span className="primary-badge">Primary</span>}</div><p>{vehicle.nickname||vehicle.model||vehicle.vehicleType}</p><small>{vehicle.vehicleType}{vehicle.color?` · ${vehicle.color}`:''}</small></div><button type="button" className="remove-button" onClick={()=>void removeVehicle(vehicle.id)}>Remove</button></article>)}
      </section>
    </section>
  </main>
}
