import { useState, useEffect } from 'react'
import Navbar from '../components/Navbar'
import { certificateApi } from '../api/certificateApi'
import toast from 'react-hot-toast'
import {
    FiPlus, FiUpload, FiEye, FiEyeOff, FiTrash2, FiEdit2,
    FiAward, FiLock, FiGlobe
} from 'react-icons/fi'

export default function TeacherDashboard() {
    const [certificates, setCertificates] = useState([])
    const [loading, setLoading] = useState(true)
    const [showModal, setShowModal] = useState(false)
    const [editCert, setEditCert] = useState(null)
    const [form, setForm] = useState({ title: '', description: '', category: '', issuerName: '', issueDate: '', isPublic: true })
    const [uploadingId, setUploadingId] = useState(null)

    const CATEGORIES = ['تدريب', 'شهادة احترافية', 'برنامج', 'ورشة عمل', 'مسابقة', 'أخرى']

    useEffect(() => { fetchCertificates() }, [])

    const fetchCertificates = async () => {
        try {
            const { data } = await certificateApi.getAll()
            setCertificates(data)
        } finally { setLoading(false) }
    }

    const resetForm = () => { setForm({ title: '', description: '', category: '', issuerName: '', issueDate: '', isPublic: true }); setEditCert(null) }

    const openEdit = (cert) => {
        setEditCert(cert)
        setForm({ title: cert.title, description: cert.description || '', category: cert.category || '', issuerName: cert.issuerName || '', issueDate: cert.issueDate || '', isPublic: cert.isPublic })
        setShowModal(true)
    }

    const handleSubmit = async (e) => {
        e.preventDefault()
        try {
            if (editCert) {
                const { data } = await certificateApi.update(editCert.id, form)
                setCertificates(prev => prev.map(c => c.id === data.id ? data : c))
                toast.success('تم تحديث الشهادة')
            } else {
                const { data } = await certificateApi.create(form)
                setCertificates(prev => [data, ...prev])
                toast.success('تمت إضافة الشهادة')
            }
            setShowModal(false); resetForm()
        } catch (err) { toast.error(err.response?.data?.message || 'حدث خطأ') }
    }

    const handleFileUpload = async (certId, file) => {
        setUploadingId(certId)
        try {
            await certificateApi.uploadFile(certId, file)
            toast.success('تم رفع الملف بنجاح')
            fetchCertificates()
        } catch { toast.error('فشل رفع الملف') }
        finally { setUploadingId(null) }
    }

    const handleToggle = async (id) => {
        try {
            await certificateApi.togglePrivacy(id)
            setCertificates(prev => prev.map(c => c.id === id ? { ...c, isPublic: !c.isPublic } : c))
            toast.success('تم تغيير إعداد الخصوصية')
        } catch { toast.error('حدث خطأ') }
    }

    const handleDelete = async (id) => {
        if (!confirm('هل أنتِ متأكدة من حذف هذه الشهادة؟')) return
        try {
            await certificateApi.delete(id)
            setCertificates(prev => prev.filter(c => c.id !== id))
            toast.success('تم حذف الشهادة')
        } catch { toast.error('فشل الحذف') }
    }

    return (
        <div className="min-h-screen bg-dark-900">
            <Navbar />
            <main className="max-w-7xl mx-auto px-6 py-8">
                {/* Header */}
                <div className="flex items-center justify-between mb-8">
                    <div>
                        <h1 className="page-title">محفظتي الرقمية</h1>
                        <p className="text-gray-500 mt-1">{certificates.length} شهادة وإنجاز</p>
                    </div>
                    <button className="btn-primary flex items-center gap-2" onClick={() => { resetForm(); setShowModal(true) }}>
                        <FiPlus /> إضافة شهادة
                    </button>
                </div>

                {/* Stats */}
                <div className="grid grid-cols-3 gap-4 mb-8">
                    {[
                        { label: 'إجمالي الشهادات', value: certificates.length, color: 'primary' },
                        { label: 'عامة', value: certificates.filter(c => c.isPublic).length, color: 'green' },
                        { label: 'خاصة', value: certificates.filter(c => !c.isPublic).length, color: 'orange' },
                    ].map(s => (
                        <div key={s.label} className="card text-center">
                            <div className={`text-3xl font-black text-${s.color}-400 mb-1`}>{s.value}</div>
                            <div className="text-gray-500 text-sm">{s.label}</div>
                        </div>
                    ))}
                </div>

                {/* Certificates Grid */}
                {loading ? (
                    <div className="flex items-center justify-center py-20">
                        <div className="w-8 h-8 border-2 border-primary-500 border-t-transparent rounded-full animate-spin" />
                    </div>
                ) : certificates.length === 0 ? (
                    <div className="card text-center py-16">
                        <FiAward size={48} className="text-gray-700 mx-auto mb-4" />
                        <p className="text-gray-500">لا توجد شهادات بعد. أضيفي أول شهادة!</p>
                    </div>
                ) : (
                    <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-6">
                        {certificates.map(cert => (
                            <div key={cert.id} className="card group relative overflow-hidden">
                                {/* Privacy Badge */}
                                <div className="flex items-center justify-between mb-3">
                                    <span className={cert.isPublic ? 'badge-public' : 'badge-private'}>
                                        {cert.isPublic ? <><FiGlobe className="inline ml-1" size={10} />عامة</> : <><FiLock className="inline ml-1" size={10} />خاصة</>}
                                    </span>
                                    {cert.category && <span className="badge bg-primary-900/50 text-primary-300 border border-primary-700/30">{cert.category}</span>}
                                </div>

                                {/* File Preview */}
                                {cert.fileUrl && (
                                    <div className="mb-3 rounded-xl overflow-hidden h-32 bg-dark-700">
                                        {cert.fileType === 'IMAGE'
                                            ? <img src={cert.fileUrl} alt={cert.title} className="w-full h-full object-cover" />
                                            : <div className="w-full h-full flex items-center justify-center text-gray-500">
                                                <span className="text-4xl">📄</span>
                                            </div>
                                        }
                                    </div>
                                )}

                                <h3 className="font-bold text-gray-100 mb-1 line-clamp-2">{cert.title}</h3>
                                {cert.issuerName && <p className="text-sm text-gray-500 mb-1">{cert.issuerName}</p>}
                                {cert.issueDate && <p className="text-xs text-gray-600 mb-3">{cert.issueDate}</p>}

                                {/* Rating */}
                                {cert.averageRating > 0 && (
                                    <div className="flex items-center gap-1 mb-3">
                                        <span className="text-yellow-400 text-sm">{'★'.repeat(Math.round(cert.averageRating))}</span>
                                        <span className="text-gray-500 text-xs">({cert.evaluationCount} تقييم)</span>
                                    </div>
                                )}

                                {/* Actions */}
                                <div className="flex items-center gap-2 mt-4 pt-4 border-t border-dark-600">
                                    <button onClick={() => openEdit(cert)}
                                        className="flex-1 flex items-center justify-center gap-1 text-xs text-gray-400 hover:text-primary-400 transition-colors py-2 rounded-lg hover:bg-primary-900/20">
                                        <FiEdit2 size={12} /> تعديل
                                    </button>

                                    <label className="flex-1 flex items-center justify-center gap-1 text-xs text-gray-400 hover:text-green-400 transition-colors py-2 rounded-lg hover:bg-green-900/20 cursor-pointer">
                                        {uploadingId === cert.id ? <span className="w-3 h-3 border border-green-400 border-t-transparent rounded-full animate-spin" /> : <FiUpload size={12} />}
                                        رفع ملف
                                        <input type="file" className="hidden" accept="image/*,application/pdf"
                                            onChange={(e) => e.target.files?.[0] && handleFileUpload(cert.id, e.target.files[0])} />
                                    </label>

                                    <button onClick={() => handleToggle(cert.id)}
                                        className="flex items-center justify-center gap-1 text-xs text-gray-400 hover:text-orange-400 transition-colors py-2 px-2 rounded-lg hover:bg-orange-900/20">
                                        {cert.isPublic ? <FiEyeOff size={12} /> : <FiEye size={12} />}
                                    </button>

                                    <button onClick={() => handleDelete(cert.id)}
                                        className="flex items-center justify-center py-2 px-2 rounded-lg text-gray-500 hover:text-red-400 hover:bg-red-900/20 transition-colors">
                                        <FiTrash2 size={12} />
                                    </button>
                                </div>
                            </div>
                        ))}
                    </div>
                )}
            </main>

            {/* Modal */}
            {showModal && (
                <div className="fixed inset-0 bg-black/60 backdrop-blur-sm flex items-center justify-center z-50 p-4">
                    <div className="bg-dark-800 border border-dark-600 rounded-3xl p-6 w-full max-w-lg max-h-[90vh] overflow-y-auto">
                        <h2 className="text-xl font-bold text-gray-100 mb-5">
                            {editCert ? 'تعديل الشهادة' : 'إضافة شهادة جديدة'}
                        </h2>
                        <form onSubmit={handleSubmit} className="space-y-4">
                            <input type="text" placeholder="عنوان الشهادة *" className="input-field"
                                value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
                            <textarea placeholder="وصف الشهادة" className="input-field h-24 resize-none"
                                value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
                            <select className="input-field" value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })}>
                                <option value="">اختاري الفئة</option>
                                {CATEGORIES.map(c => <option key={c} value={c}>{c}</option>)}
                            </select>
                            <input type="text" placeholder="جهة الإصدار" className="input-field"
                                value={form.issuerName} onChange={(e) => setForm({ ...form, issuerName: e.target.value })} />
                            <input type="text" placeholder="تاريخ الإصدار (مثال: 2024)" className="input-field"
                                value={form.issueDate} onChange={(e) => setForm({ ...form, issueDate: e.target.value })} />
                            <label className="flex items-center gap-3 cursor-pointer">
                                <div onClick={() => setForm({ ...form, isPublic: !form.isPublic })}
                                    className={`w-12 h-6 rounded-full transition-all relative ${form.isPublic ? 'bg-primary-600' : 'bg-dark-600'}`}>
                                    <div className={`absolute top-1 w-4 h-4 rounded-full bg-white transition-all ${form.isPublic ? 'right-1' : 'left-1'}`} />
                                </div>
                                <span className="text-gray-300 text-sm">{form.isPublic ? 'عامة - مرئية للجميع' : 'خاصة - للمديرة فقط'}</span>
                            </label>
                            <div className="flex gap-3 pt-2">
                                <button type="submit" className="btn-primary flex-1">حفظ</button>
                                <button type="button" className="btn-secondary flex-1" onClick={() => { setShowModal(false); resetForm() }}>إلغاء</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    )
}
