import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'
import { authApi } from '../api/authApi'
import toast from 'react-hot-toast'
import { FiLogIn, FiMail, FiLock } from 'react-icons/fi'

export default function Login() {
    const [form, setForm] = useState({ email: '', password: '' })
    const [loading, setLoading] = useState(false)
    const { login } = useAuth()
    const navigate = useNavigate()

    const handleSubmit = async (e) => {
        e.preventDefault()
        setLoading(true)
        try {
            const { data } = await authApi.login(form)
            login(data)
            toast.success(`مرحباً بكِ، ${data.name}!`)
            navigate('/dashboard')
        } catch (err) {
            toast.error(err.response?.data?.message || 'فشل تسجيل الدخول')
        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="min-h-screen flex items-center justify-center bg-dark-900 relative overflow-hidden">
            {/* Background Glow */}
            <div className="absolute inset-0 pointer-events-none">
                <div className="absolute top-1/4 right-1/4 w-96 h-96 bg-primary-800/20 rounded-full blur-3xl" />
                <div className="absolute bottom-1/4 left-1/4 w-72 h-72 bg-accent/10 rounded-full blur-3xl" />
            </div>

            <div className="relative w-full max-w-md mx-4">
                {/* Logo */}
                <div className="text-center mb-8">
                    <h1 className="text-5xl font-black text-transparent bg-clip-text bg-gradient-to-l from-primary-400 to-accent-light mb-2">
                        أثري رقمي
                    </h1>
                    <p className="text-gray-400">منصة المحافظ الرقمية للمعلمات</p>
                </div>

                {/* Card */}
                <div className="glass rounded-3xl p-8">
                    <h2 className="text-2xl font-bold text-gray-100 mb-6 flex items-center gap-2">
                        <FiLogIn className="text-primary-400" />
                        تسجيل الدخول
                    </h2>

                    <form onSubmit={handleSubmit} className="space-y-5">
                        <div>
                            <label className="text-sm text-gray-400 mb-1.5 block">البريد الإلكتروني</label>
                            <div className="relative">
                                <FiMail className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-500" />
                                <input
                                    type="email"
                                    placeholder="example@mkhg.moe.gov.sa"
                                    className="input-field pr-10"
                                    value={form.email}
                                    onChange={(e) => setForm({ ...form, email: e.target.value })}
                                    required
                                />
                            </div>
                        </div>

                        <div>
                            <label className="text-sm text-gray-400 mb-1.5 block">كلمة المرور</label>
                            <div className="relative">
                                <FiLock className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-500" />
                                <input
                                    type="password"
                                    placeholder="••••••••"
                                    className="input-field pr-10"
                                    value={form.password}
                                    onChange={(e) => setForm({ ...form, password: e.target.value })}
                                    required
                                />
                            </div>
                        </div>

                        <button type="submit" className="btn-primary w-full" disabled={loading}>
                            {loading ? 'جاري الدخول...' : 'دخول'}
                        </button>
                    </form>

                    <p className="text-center text-gray-500 text-sm mt-6">
                        ليس لديكِ حساب؟{' '}
                        <Link to="/register" className="text-primary-400 hover:text-primary-300 font-bold">
                            سجّلي الآن
                        </Link>
                    </p>
                </div>
            </div>
        </div>
    )
}
