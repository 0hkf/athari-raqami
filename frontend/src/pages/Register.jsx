import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'
import { authApi } from '../api/authApi'
import toast from 'react-hot-toast'
import { FiUserPlus, FiMail, FiLock, FiUser, FiHome } from 'react-icons/fi'

const STAGES = ['ابتدائي', 'متوسط', 'ثانوي', 'رياض أطفال']

export default function Register() {
    const [form, setForm] = useState({
        name: '', email: '', password: '', role: 'TEACHER',
        schoolName: '', educationalStage: ''
    })
    const [loading, setLoading] = useState(false)
    const { login } = useAuth()
    const navigate = useNavigate()

    const set = (field) => (e) => setForm({ ...form, [field]: e.target.value })

    const handleSubmit = async (e) => {
        e.preventDefault()
        setLoading(true)
        try {
            const { data } = await authApi.register(form)
            login(data)
            toast.success('تم إنشاء الحساب بنجاح!')
            navigate('/dashboard')
        } catch (err) {
            toast.error(err.response?.data?.message || 'فشل إنشاء الحساب')
        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="min-h-screen flex items-center justify-center bg-dark-900 relative overflow-hidden py-10">
            <div className="absolute inset-0 pointer-events-none">
                <div className="absolute top-1/3 right-1/3 w-96 h-96 bg-accent/10 rounded-full blur-3xl" />
            </div>

            <div className="relative w-full max-w-lg mx-4">
                <div className="text-center mb-8">
                    <h1 className="text-4xl font-black text-transparent bg-clip-text bg-gradient-to-l from-primary-400 to-accent-light">
                        أثري رقمي
                    </h1>
                    <p className="text-gray-400 mt-1">إنشاء حساب جديد</p>
                </div>

                <div className="glass rounded-3xl p-8">
                    <h2 className="text-2xl font-bold text-gray-100 mb-6 flex items-center gap-2">
                        <FiUserPlus className="text-accent-light" />
                        التسجيل
                    </h2>

                    <form onSubmit={handleSubmit} className="space-y-4">
                        {/* Role Toggle */}
                        <div className="flex bg-dark-700 rounded-xl p-1 gap-1">
                            {['TEACHER', 'PRINCIPAL'].map((r) => (
                                <button key={r} type="button"
                                    className={`flex-1 py-2 rounded-lg text-sm font-bold transition-all ${form.role === r
                                            ? 'bg-gradient-to-r from-primary-600 to-accent text-white shadow-lg'
                                            : 'text-gray-400 hover:text-gray-200'
                                        }`}
                                    onClick={() => setForm({ ...form, role: r })}>
                                    {r === 'TEACHER' ? '👩‍🏫 معلمة' : '👩‍💼 مديرة'}
                                </button>
                            ))}
                        </div>

                        <div>
                            <label className="text-sm text-gray-400 mb-1.5 block">الاسم الكامل</label>
                            <div className="relative">
                                <FiUser className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-500" />
                                <input type="text" placeholder="اسمك الكامل" className="input-field pr-10"
                                    value={form.name} onChange={set('name')} required />
                            </div>
                        </div>

                        <div>
                            <label className="text-sm text-gray-400 mb-1.5 block">البريد الإلكتروني التعليمي</label>
                            <div className="relative">
                                <FiMail className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-500" />
                                <input type="email" placeholder="t123@mkhg.moe.gov.sa" className="input-field pr-10"
                                    value={form.email} onChange={set('email')} required />
                            </div>
                            <p className="text-xs text-gray-600 mt-1">يجب أن ينتهي بـ moe.gov.sa</p>
                        </div>

                        <div>
                            <label className="text-sm text-gray-400 mb-1.5 block">كلمة المرور</label>
                            <div className="relative">
                                <FiLock className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-500" />
                                <input type="password" placeholder="8 أحرف على الأقل" className="input-field pr-10"
                                    value={form.password} onChange={set('password')} required minLength={8} />
                            </div>
                        </div>

                        <div>
                            <label className="text-sm text-gray-400 mb-1.5 block">اسم المدرسة</label>
                            <div className="relative">
                                <FiHome className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-500" />
                                <input type="text" placeholder="مدرسة الأميرة نورة" className="input-field pr-10"
                                    value={form.schoolName} onChange={set('schoolName')} required />
                            </div>
                        </div>

                        {form.role === 'TEACHER' && (
                            <div>
                                <label className="text-sm text-gray-400 mb-1.5 block">المرحلة التعليمية</label>
                                <select className="input-field" value={form.educationalStage} onChange={set('educationalStage')}>
                                    <option value="">اختاري المرحلة</option>
                                    {STAGES.map(s => <option key={s} value={s}>{s}</option>)}
                                </select>
                            </div>
                        )}

                        <button type="submit" className="btn-primary w-full mt-2" disabled={loading}>
                            {loading ? 'جاري إنشاء الحساب...' : 'إنشاء الحساب'}
                        </button>
                    </form>

                    <p className="text-center text-gray-500 text-sm mt-5">
                        لديكِ حساب؟{' '}
                        <Link to="/login" className="text-primary-400 hover:text-primary-300 font-bold">
                            تسجيل الدخول
                        </Link>
                    </p>
                </div>
            </div>
        </div>
    )
}
