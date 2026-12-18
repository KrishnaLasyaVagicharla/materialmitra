import { Routes, Route, Navigate } from 'react-router-dom'
import Navbar from './components/Navbar'
import ProtectedRoute from './components/ProtectedRoute'
import Login from './pages/Login'
import Register from './pages/Register'
import Dashboard from './pages/Dashboard'
import Marketplace from './pages/Marketplace'
import ListingDetails from './pages/ListingDetails'
import MyListings from './pages/MyListings'
import IncomingRequests from './pages/IncomingRequests'
import MyRequests from './pages/MyRequests'
import Exchanges from './pages/Exchanges'
import Moderation from './pages/Moderation'
import Reports from './pages/Reports'
import PostNeed from './pages/PostNeed'
import BuyerNeeds from './pages/BuyerNeeds'

export default function App() {
  return (
    <>
      <Navbar />
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path="/dashboard" element={<ProtectedRoute><Dashboard /></ProtectedRoute>} />
        <Route path="/marketplace" element={<ProtectedRoute><Marketplace /></ProtectedRoute>} />
        <Route path="/listings/:id" element={<ProtectedRoute><ListingDetails /></ProtectedRoute>} />
        <Route path="/my-listings" element={<ProtectedRoute><MyListings /></ProtectedRoute>} />
        <Route path="/incoming-requests" element={<ProtectedRoute><IncomingRequests /></ProtectedRoute>} />
        <Route path="/my-requests" element={<ProtectedRoute><MyRequests /></ProtectedRoute>} />
        <Route path="/exchanges" element={<ProtectedRoute><Exchanges /></ProtectedRoute>} />
        <Route path="/moderation" element={<ProtectedRoute><Moderation /></ProtectedRoute>} />
        <Route path="/reports" element={<ProtectedRoute><Reports /></ProtectedRoute>} />
                <Route path="/post-need" element={<ProtectedRoute><PostNeed /></ProtectedRoute>} />
        <Route path="/buyer-needs" element={<ProtectedRoute><BuyerNeeds /></ProtectedRoute>} />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    </>
  )
}