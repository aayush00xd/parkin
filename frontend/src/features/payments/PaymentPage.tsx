import { useEffect, useState } from 'react'
import { apiClient } from '../../api/client'

type Payment={id:number;gatewayReference:string;amount:number;currency:string;status:string;invoiceNumber?:string}
type Estimate={chargedMinutes:number;subtotal:number;taxAmount:number;totalAmount:number}

export default function PaymentPage(){
 const [payments,setPayments]=useState<Payment[]>([])
 const [estimate,setEstimate]=useState<Estimate|null>(null)
 const [sessionId,setSessionId]=useState('')
 const [amount,setAmount]=useState('')
 const [error,setError]=useState('')

 async function load(){try{const {data}=await apiClient.get<Payment[]>('/payments/me');setPayments(data)}catch{setError('Unable to load payments')}}
 useEffect(()=>{void load()},[])

 async function estimateCharge(){setError('');try{const {data}=await apiClient.post<Estimate>('/pricing/estimate',{locationId:1,sessionId:Number(sessionId)});setEstimate(data);setAmount(data.totalAmount.toFixed(2))}catch{setError('Unable to estimate parking charge')}}
 async function pay(){setError('');try{await apiClient.post('/payments',{parkingSessionId:Number(sessionId),amount:Number(amount),idempotencyKey:crypto.randomUUID()});await load()}catch{setError('Mock payment failed')}}

 return <main className="payment-page"><header className="parking-header"><div><span className="eyebrow">Billing</span><h1>Payments and invoices</h1></div></header>{error&&<div className="error-banner" role="alert">{error}</div>}<section className="booking-layout"><form className="vehicle-form" onSubmit={e=>{e.preventDefault();void estimateCharge()}}><h2>Pay for session</h2><label>Parking session ID<input required type="number" value={sessionId} onChange={e=>setSessionId(e.target.value)}/></label><button type="submit">Estimate charge</button>{estimate&&<div className="charge-summary"><p>Charged minutes: {estimate.chargedMinutes}</p><p>Subtotal: ₹{estimate.subtotal.toFixed(2)}</p><p>Tax: ₹{estimate.taxAmount.toFixed(2)}</p><strong>Total: ₹{estimate.totalAmount.toFixed(2)}</strong></div>}<label>Payment amount<input required type="number" min="0.01" step="0.01" value={amount} onChange={e=>setAmount(e.target.value)}/></label><button type="button" onClick={()=>void pay()}>Pay with mock gateway</button></form><section className="vehicle-list"><h2>Payment history</h2>{payments.length===0&&<div className="empty-state">No payments yet.</div>}{payments.map(p=><article className="vehicle-card" key={p.id}><div className="vehicle-icon">₹</div><div><div className="vehicle-title"><strong>{p.currency} {p.amount.toFixed(2)}</strong><span className="primary-badge">{p.status}</span></div><p>{p.gatewayReference}</p><small>{p.invoiceNumber?`Invoice ${p.invoiceNumber}`:'Invoice pending'}</small></div></article>)}</section></section></main>
}
