import { HashRouter, Navigate, Route, Routes } from 'react-router-dom'
import './App.css'
import AuthPage from './features/auth/AuthPage'
import DashboardPage from './features/dashboard/DashboardPage'
import ParkingPage from './features/parking/ParkingPage'
import VehiclePage from './features/vehicles/VehiclePage'
import BookingPage from './features/booking/BookingPage'
import PaymentPage from './features/payments/PaymentPage'
import { ProtectedRoute } from './routes/ProtectedRoute'
import NotificationPage from './features/notifications/NotificationPage'
import RoleBasedLayout from './layouts/RoleBasedLayout'
import OperatorPage from './features/operator/OperatorPage'
import AdminDashboard from './features/analytics/AdminDashboard'
import SupportPage from './features/support/SupportPage'

function App() {
  return (
    <HashRouter>
      <Routes>
        <Route path="/auth" element={<AuthPage />} />
        <Route
          path="/dashboard"
          element={
            <ProtectedRoute>
              <RoleBasedLayout><DashboardPage /></RoleBasedLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/parking"
          element={
            <ProtectedRoute roles={['SUPER_ADMIN', 'PARKING_ADMIN', 'PARKING_OPERATOR']}>
              <RoleBasedLayout><ParkingPage /></RoleBasedLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/vehicles"
          element={
            <ProtectedRoute roles={['CUSTOMER']}>
              <RoleBasedLayout>
                <VehiclePage />
              </RoleBasedLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/bookings"
          element={
            <ProtectedRoute roles={['CUSTOMER']}>
              <RoleBasedLayout><BookingPage /></RoleBasedLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/payments"
          element={
            <ProtectedRoute roles={['CUSTOMER']}>
              <RoleBasedLayout><PaymentPage /></RoleBasedLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/notifications"
          element={
            <ProtectedRoute roles={['CUSTOMER']}>
              <RoleBasedLayout><NotificationPage /></RoleBasedLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/operator"
          element={
            <ProtectedRoute roles={['PARKING_OPERATOR', 'SECURITY_GUARD', 'PARKING_ADMIN', 'SUPER_ADMIN']}>
              <RoleBasedLayout><OperatorPage /></RoleBasedLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin-dashboard"
          element={
            <ProtectedRoute roles={['SUPER_ADMIN', 'ADMIN']}>
              <RoleBasedLayout><AdminDashboard /></RoleBasedLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin"
          element={
            <ProtectedRoute roles={['SUPER_ADMIN', 'PARKING_ADMIN']}>
              <RoleBasedLayout><AdminDashboard /></RoleBasedLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/support"
          element={
            <ProtectedRoute roles={['CUSTOMER', 'PARKING_ADMIN', 'SUPER_ADMIN']}>
              <RoleBasedLayout><SupportPage /></RoleBasedLayout>
            </ProtectedRoute>
          }
        />
        <Route path="/unauthorized" element={<main><h1>Unauthorized</h1></main>} />
        <Route path="*" element={<Navigate to="/dashboard" replace />} />
      </Routes>
    </HashRouter>
  )
}

export default App
