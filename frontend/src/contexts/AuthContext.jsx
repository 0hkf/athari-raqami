import { createContext, useContext, useState, useEffect } from 'react'
import axios from '../api/axios'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
    const [user, setUser] = useState(() => {
        const stored = localStorage.getItem('athari_user')
        return stored ? JSON.parse(stored) : null
    })

    const login = (userData) => {
        localStorage.setItem('athari_user', JSON.stringify(userData))
        localStorage.setItem('athari_token', userData.accessToken)
        setUser(userData)
    }

    const logout = () => {
        localStorage.removeItem('athari_user')
        localStorage.removeItem('athari_token')
        setUser(null)
    }

    const isTeacher = user?.role === 'TEACHER'
    const isPrincipal = user?.role === 'PRINCIPAL'

    return (
        <AuthContext.Provider value={{ user, login, logout, isTeacher, isPrincipal }}>
            {children}
        </AuthContext.Provider>
    )
}

export const useAuth = () => {
    const ctx = useContext(AuthContext)
    if (!ctx) throw new Error('useAuth must be used within AuthProvider')
    return ctx
}
