import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import Navbar from '../components/Navbar'
import { useAuth } from '../contexts/AuthContext'
import { searchApi, evaluationApi } from '../api/evaluationApi'
import toast from 'react-hot-toast'
import { FiUsers, FiStar, FiAward, FiChevronLeft } from 'react-icons/fi'

export default function PrincipalDashboard() {
    const { user } = useAuth()
    const [teachers, setTeachers] = useState([])
    const [selectedTeacher, setSelectedTeacher] = useState(null)
    const [certs, setCerts] = useState([])
    const [evalModal, setEvalModal] = useState(null)
    const [evalForm, setEvalForm] = useState({ rating: 5, comment: '' })
    const [loading, setLoading] = useState(true)

    useEffect(() => {
        const fetchTeachers = async () => {
            try {
                const { data } = await searchApi.schoolTeachers(user.schoolName)
                setTeachers(data)
            } finally { setLoading(false) }
        }
        fetchTeachers()
    }, [user.schoolName])

    const selectTeacher = async (teacher) => {
        setSelectedTeacher(teacher)
        try {
            const { data } = await searchApi.teachers('')
            const { data: certData } = await import('../api/axios').then(m => m.default.get(`/search/teachers/${teacher.id}/certificates`))
            setCerts(certData)
        } catch { setCerts([]) }
    }

    const submitEval = async (e) => {
        e.preventDefault()
        try {
            await evaluationApi.add({ certificateId: evalModal.id, ...evalForm })
            toast.success('تم إرسال التقييم بنجاح')
            setEvalModal(null)
        } catch (err) { toast.error(err.response?.data?.message || 'حدث خطأ') }
    }

    return (
        <div className="min-h-screen bg-dark-900">
            <Navbar />
            <main className="max-w-7xl mx-auto px-6 py-8">
                <div className="mb-8">
                    <h1 className="page-title">لوحة المديرة</h1>
                    <p className="text-gray-500 mt-1">مدرسة {user.schoolName}</p>
                </div>

                {/* Stats Banner */}
                <div className="card bg-gradient-to-l from-primary-900/40 to-accent/10 border-primary-700/30 mb-8 flex items-center justify-between">
                    <div>
                        <div className="text-4xl font-black text-primary-400">{teachers.length}</div>
                        <div className="text-gray-400">معلمة في مدرستك</div>
                    </div>
                    <FiUsers size={48} className="text-primary-800" />
                </div>

                <div className="grid lg:grid-cols-3 gap-6">
                    {/* Teachers List */}
                    <div className="lg:col-span-1">
                        <h2 className="section-title mb-4 flex items-center gap-2">
                            <FiUsers className="text-primary-400" /> المعلمات
                        </h2>
                        {loading ? (
                            <div className="flex justify-center py-8">
                                <div className="w-6 h-6 border-2 border-primary-500 border-t-transparent rounded-full animate-spin" />
                            </div>
                        ) : teachers.length === 0 ? (
                            <div className="card text-center py-8">
                                <p className="text-gray-500 text-sm">لا توجد معلمات في مدرستك بعد</p>
                            </div>
                        ) : (
                            <div className="space-y-3">
                                {teachers.map(t => (
                                    <button key={t.id} onClick={() => selectTeacher(t)}
                                        className={`w-full card text-right flex items-center gap-3 hover:border-primary-600/50 transition-all ${selectedTeacher?.id === t.id ? 'border-primary-600 bg-primary-900/20' : ''}`}>
                                        <div className="w-10 h-10 rounded-full bg-gradient-to-br from-primary-500 to-accent flex items-center justify-center text-white font-bold flex-shrink-0">
                                            {t.name[0]}
                                        </div>
                                        <div className="flex-1 min-w-0">
                                            <div className="font-semibold text-gray-200 truncate">{t.name}</div>
                                            <div className="text-xs text-gray-500">{t.educationalStage || 'معلمة'} • {t.certificateCount} شهادة</div>
                                        </div>
                                        <FiChevronLeft className="text-gray-600 flex-shrink-0" />
                                    </button>
                                ))}
                            </div>
                        )}
                    </div>

                    {/* Certificates Panel */}
                    <div className="lg:col-span-2">
                        {!selectedTeacher ? (
                            <div className="card h-full flex items-center justify-center py-20">
                                <div className="text-center">
                                    <FiAward size={48} className="text-gray-700 mx-auto mb-3" />
                                    <p className="text-gray-500">اختاري معلمة لعرض شهاداتها</p>
                                </div>
                            </div>
                        ) : (
                            <>
                                <h2 className="section-title mb-4">شهادات {selectedTeacher.name}</h2>
                                {certs.length === 0 ? (
                                    <div className="card text-center py-10">
                                        <p className="text-gray-500 text-sm">لا توجد شهادات عامة لهذه المعلمة</p>
                                    </div>
                                ) : (
                                    <div className="grid sm:grid-cols-2 gap-4">
                                        {certs.map(cert => (
                                            <div key={cert.id} className="card">
                                                <h3 className="font-semibold text-gray-200 mb-1 line-clamp-2">{cert.title}</h3>
                                                {cert.issuerName && <p className="text-xs text-gray-500 mb-1">{cert.issuerName}</p>}
                                                {cert.averageRating > 0 && (
                                                    <div className="text-yellow-400 text-sm mb-3">
                                                        {'★'.repeat(Math.round(cert.averageRating))} <span className="text-gray-600 text-xs">({cert.evaluationCount})</span>
                                                    </div>
                                                )}
                                                <button onClick={() => setEvalModal(cert)}
                                                    className="w-full flex items-center justify-center gap-2 py-2 px-4 bg-accent/10 border border-accent/30 text-accent-light rounded-xl hover:bg-accent/20 transition-all text-sm font-bold mt-2">
                                                    <FiStar size={14} /> تقييم الشهادة
                                                </button>
                                            </div>
                                        ))}
                                    </div>
                                )}
                            </>
                        )}
                    </div>
                </div>
            </main>

            {/* Evaluation Modal */}
            {evalModal && (
                <div className="fixed inset-0 bg-black/60 backdrop-blur-sm flex items-center justify-center z-50 p-4">
                    <div className="bg-dark-800 border border-dark-600 rounded-3xl p-6 w-full max-w-md">
                        <h2 className="text-xl font-bold text-gray-100 mb-1">تقييم الشهادة</h2>
                        <p className="text-gray-500 text-sm mb-5">{evalModal.title}</p>
                        <form onSubmit={submitEval} className="space-y-4">
                            <div>
                                <label className="text-sm text-gray-400 mb-2 block">التقييم</label>
                                <div className="flex gap-2">
                                    {[1, 2, 3, 4, 5].map(n => (
                                        <button key={n} type="button" onClick={() => setEvalForm(f => ({ ...f, rating: n }))}
                                            className={`text-3xl transition-transform hover:scale-110 ${n <= evalForm.rating ? 'text-yellow-400' : 'text-gray-700'}`}>
                                            ★
                                        </button>
                                    ))}
                                </div>
                            </div>
                            <textarea placeholder="تعليق (اختياري)" className="input-field h-24 resize-none"
                                value={evalForm.comment} onChange={(e) => setEvalForm({ ...evalForm, comment: e.target.value })} />
                            <div className="flex gap-3">
                                <button type="submit" className="btn-primary flex-1">إرسال التقييم</button>
                                <button type="button" className="btn-secondary flex-1" onClick={() => setEvalModal(null)}>إلغاء</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    )
}
