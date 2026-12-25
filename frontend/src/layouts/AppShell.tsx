import type { ReactNode } from 'react'
import { NavLink } from 'react-router-dom'
import { useAuthStore } from '../store/authStore'

const customerLinks=[['Overview','/dashboard'],['Vehicles','/vehicles'],['Bookings','/bookings'],['Payments','/payments'],['Support','/support'],['Notifications','/notifications']]
const adminLinks=[['Analytics','/admin'],['Parking','/parking'],['Operator','/operator']]

export default function AppShell({children}:{children:ReactNode}){
 const {user,clearSession}=useAuthStore()
 const hasAdmin=user?.roles.some(role=>['SUPER_ADMIN','PARKING_ADMIN','PARKING_OPERATOR','SECURITY_GUARD'].includes(role))
 return <div className="app-shell"><aside className="app-sidebar"><div className="sidebar-brand"><span>SP</span><b>Smart Parking</b></div><nav>{customerLinks.map(([label,path])=><NavLink key={path} to={path} className={({isActive})=>isActive?'sidebar-link active':'sidebar-link'}>{label}</NavLink>)}</nav>{hasAdmin&&<><p className="nav-label">Operations</p><nav>{adminLinks.map(([label,path])=><NavLink key={path} to={path} className={({isActive})=>isActive?'sidebar-link active':'sidebar-link'}>{label}</NavLink>)}</nav></>}<button className="sidebar-signout" onClick={clearSession}>Sign out</button></aside><main className="app-main"><header className="app-header"><div><span className="eyebrow">Customer workspace</span><strong>{user?.fullName||'Guest'}</strong></div><span className="user-avatar">{(user?.fullName||'C').slice(0,1).toUpperCase()}</span></header><div className="app-content">{children}</div></main></div>
}
