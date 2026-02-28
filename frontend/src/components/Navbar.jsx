import { Link, useNavigate } from 'react-router-dom'
import { useState, useEffect } from 'react'
import { useAuth } from '../contexts/AuthContext'
import { notificationApi } from '../api/evaluationApi'
import { FiSearch, FiLogOut, FiBell, FiGrid } from 'react-icons/fi'

export default function Navbar() {
    const { user, logout } = useAuth()
    const navigate = useNavigate()
    const [unread, setUnread] = useState(0)
    const [showNotifs, setShowNotifs] = useState(false)
    const [notifications, setNotifications] = useState([])

    useEffect(() => {
        const fetchCount = async () => {
            try {
                const { data } = await notificationApi.getUnread()
                setUnread(data.count)
            } catch { }
        }
        if (user) fetchCount()
        const interval = setInterval(fetchCount, 30000)
        return () => clearInterval(interval)
    }, [user])

    const openNotifs = async () => {
        setShowNotifs(!showNotifs)
        if (!showNotifs) {
            try {
                const { data } = await notificationApi.getAll()
                setNotifications(data)
                if (unread > 0) {
                    await notificationApi.markAllRead()
                    setUnread(0)
                }
            } catch { }
        }
    }

    const handleLogout = () => {
        logout()
        navigate('/login')
    }

    return (
        <nav className="sticky top-0 z-50 glass border-b border-white/10 px-6 py-4">
            <div className="max-w-7xl mx-auto flex items-center justify-between">
                {/* Logo */}
                <Link to="/dashboard" className="text-2xl font-black text-transparent bg-clip-text bg-gradient-to-l from-primary-400 to-accent-light">
                    أثري رقمي
                </Link>

                {/* Actions */}
                <div className="flex items-center gap-3">
                    <Link to="/search" className="p-2 rounded-xl text-gray-400 hover:text-primary-400 hover:bg-primary-900/30 transition-all">
                        <FiSearch size={20} />
                    </Link>

                    <Link to="/dashboard" className="p-2 rounded-xl text-gray-400 hover:text-primary-400 hover:bg-primary-900/30 transition-all">
                        <FiGrid size={20} />
                    </Link>

                    {/* Notification Bell */}
                    <div className="relative">
                        <button onClick={openNotifs}
                            className="p-2 rounded-xl text-gray-400 hover:text-primary-400 hover:bg-primary-900/30 transition-all relative">
                            <FiBell size={20} />
                            {unread > 0 && (
                                <span className="absolute top-1 left-1 w-4 h-4 bg-accent text-white text-[10px] rounded-full flex items-center justify-center font-bold">
                                    {unread}
                                </span>
                            )}
                        </button>

                        {showNotifs && (
                            <div className="absolute left-0 mt-2 w-80 bg-dark-800 border border-dark-600 rounded-2xl shadow-2xl p-4">
                                <h3 className="font-bold text-gray-200 mb-3">الإشعارات</h3>
                                {notifications.length === 0 ? (
                                    <p className="text-gray-500 text-sm text-center py-4">لا توجد إشعارات</p>
                                ) : (
                                    <div className="space-y-2 max-h-64 overflow-y-auto">
                                        {notifications.map(n => (
                                            <div key={n.id} className={`p-3 rounded-xl text-sm ${!n.isRead ? 'bg-primary-900/30 border border-primary-700/30' : 'bg-dark-700'}`}>
                                                <p className="text-gray-300">{n.message}</p>
                                                <p className="text-gray-600 text-xs mt-1">{new Date(n.createdAt).toLocaleDateString('ar-SA')}</p>
                                            </div>
                                        ))}
                                    </div>
                                )}
                            </div>
                        )}
                    </div>

                    {/* User + Logout */}
                    <div className="flex items-center gap-2 bg-dark-700 rounded-xl px-3 py-2">
                        <span className="text-sm text-gray-300 font-medium">{user?.name?.split(' ')[0]}</span>
                        <div className="w-8 h-8 rounded-full bg-gradient-to-br from-primary-500 to-accent flex items-center justify-center text-white font-bold text-sm">
                            {user?.name?.[0]}
                        </div>
                    </div>

                    <button onClick={handleLogout}
                        className="p-2 rounded-xl text-gray-500 hover:text-red-400 hover:bg-red-900/20 transition-all">
                        <FiLogOut size={20} />
                    </button>
                </div>
            </div>
        </nav>
    )
}
