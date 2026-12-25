import { useEffect,useState } from 'react'
import SockJS from 'sockjs-client'
import { Client } from '@stomp/stompjs'
import { apiClient } from '../../api/client'

type Notification={id:number;channel:string;notificationType:string;title:string;message:string;status:string;readAt?:string;sentAt?:string}
type RealtimeEvent={type:string;subject:string;payload:unknown;occurredAt:string}

export default function NotificationPage(){
 const [notifications,setNotifications]=useState<Notification[]>([])
 const [live,setLive]=useState<RealtimeEvent[]>([])
 const [connected,setConnected]=useState(false)

 async function load(){try{const {data}=await apiClient.get<Notification[]>('/notifications/me');setNotifications(data)}catch{}}
 useEffect(()=>{void load();const client=new Client({webSocketFactory:()=>new SockJS('/ws'),reconnectDelay:5000,onConnect(){setConnected(true);client.subscribe('/topic/notifications',(message)=>{const event=JSON.parse(message.body) as RealtimeEvent;setLive(items=>[event,...items].slice(0,20));void load()})},onDisconnect(){setConnected(false)}});client.activate();return()=>{void client.deactivate()}},[])

 return <main className="notification-page"><header className="parking-header"><div><span className="eyebrow">Updates</span><h1>Notifications</h1></div><span className={connected?'live-badge online':'live-badge'}>{connected?'Live':'Connecting'}</span></header><section className="operator-layout"><section className="vehicle-list"><h2>In-app notifications</h2>{notifications.length===0&&<div className="empty-state">No notifications yet.</div>}{notifications.map(n=><article className="vehicle-card" key={n.id}><div className="vehicle-icon">N</div><div><div className="vehicle-title"><strong>{n.title}</strong><span className="primary-badge">{n.status}</span></div><p>{n.message}</p><small>{n.channel} · {n.notificationType}</small></div></article>)}</section><section className="vehicle-list"><h2>Live events</h2>{live.length===0&&<div className="empty-state">Waiting for real-time updates…</div>}{live.map((event,index)=><article className="vehicle-card" key={`${event.occurredAt}-${index}`}><div className="vehicle-icon">RT</div><div><strong>{event.type}</strong><p>{event.subject}</p><small>{new Date(event.occurredAt).toLocaleTimeString()}</small></div></article>)}</section></section></main>
}
