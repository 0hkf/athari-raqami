import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider, useAuth } from './contexts/AuthContext'
import Login from './pages/Login'
import Register from './pages/Register'
import TeacherDashboard from './pages/TeacherDashboard'
import PrincipalDashboard from './pages/PrincipalDashboard'
import Search from './pages/Search'
import PublicProfile from './pages/PublicProfile'

function PrivateRoute({ children, role }) {
    const { user } = useAuth()
    if (!user) return <Navigate to="/login" replace />
    if (role && user.role !== role) return <Navigate to="/dashboard" replace />
    return children
}

function AppRoutes() {
    const { user, isTeacher } = useAuth()

    return (
        <Routes>
            <Route path="/login" element={user ? <Navigate to="/dashboard" /> : <Login />} />
            <Route path="/register" element={user ? <Navigate to="/dashboard" /> : <Register />} />

            <Route path="/dashboard" element={
                <PrivateRoute>
                    {isTeacher ? <TeacherDashboard /> : <PrincipalDashboard />}
                </PrivateRoute>
            } />

            <Route path="/profile/:teacherId" element={
                <PrivateRoute><PublicProfile /></PrivateRoute>
            } />

            <Route path="/search" element={
                <PrivateRoute><Search /></PrivateRoute>
            } />

            <Route path="*" element={<Navigate to={user ? "/dashboard" : "/login"} />} />
        </Routes>
    )
}

export default function App() {
    return (
        <BrowserRouter>
            <AuthProvider>
                <AppRoutes />
            </AuthProvider>
        </BrowserRouter>
    )
}
