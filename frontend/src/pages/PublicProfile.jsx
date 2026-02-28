import { useState, useEffect } from 'react'
import { useParams } from 'react-router-dom'
import Navbar from '../components/Navbar'
import { searchApi } from '../api/evaluationApi'
import { FiAward, FiGlobe, FiCalendar } from 'react-icons/fi'

export default function PublicProfile() {
    const { teacherId } = useParams()
    const [certificates, setCertificates] = useState([])
    const [loading, setLoading] = useState(true)

    useEffect(() => {
        const fetch = async () => {
            try {
                const { data } = await import('../api/axios').then(m =>
                    m.default.get(`/search/teachers/${teacherId}/certificates`)
                )
                setCertificates(data)
            } finally { setLoading(false) }
        }
        fetch()
    }, [teacherId])

    const owner = certificates[0]

    return (
        <div className="min-h-screen bg-dark-900">
            <Navbar />
            <main className="max-w-4xl mx-auto px-6 py-8">
                {/* Teacher Header */}
                {owner && (
                    <div className="card mb-8 flex items-center gap-6 bg-gradient-to-l from-primary-900/30 to-transparent">
                        <div className="w-20 h-20 rounded-2xl bg-gradient-to-br from-primary-500 to-accent flex items-center justify-center text-white font-black text-3xl">
                            {owner.ownerName?.[0]}
                        </div>
                        <div>
                            <h1 className="text-2xl font-black text-gray-100">{owner.ownerName}</h1>
                            <p className="text-gray-500">{owner.schoolName}</p>
                            <div className="flex items-center gap-2 mt-1">
                                <FiGlobe size={12} className="text-primary-400" />
                                <span className="text-xs text-gray-500">{certificates.length} شهادة عامة</span>
                            </div>
                        </div>
                    </div>
                )}

                <h2 className="section-title mb-4">الشهادات والإنجازات</h2>

                {loading ? (
                    <div className="flex justify-center py-16">
                        <div className="w-8 h-8 border-2 border-primary-500 border-t-transparent rounded-full animate-spin" />
                    </div>
                ) : certificates.length === 0 ? (
                    <div className="card text-center py-14">
                        <FiAward size={40} className="text-gray-700 mx-auto mb-3" />
                        <p className="text-gray-500">لا توجد شهادات عامة لعرضها</p>
                    </div>
                ) : (
                    <div className="grid md:grid-cols-2 gap-5">
                        {certificates.map(cert => (
                            <div key={cert.id} className="card">
                                {cert.fileUrl && cert.fileType === 'IMAGE' && (
                                    <div className="rounded-xl overflow-hidden h-36 mb-4">
                                        <img src={cert.fileUrl} alt={cert.title} className="w-full h-full object-cover" />
                                    </div>
                                )}
                                {cert.category && (
                                    <span className="badge bg-primary-900/50 text-primary-300 border border-primary-700/30 mb-2 inline-block">
                                        {cert.category}
                                    </span>
                                )}
                                <h3 className="font-bold text-gray-100 mb-1">{cert.title}</h3>
                                {cert.description && <p className="text-sm text-gray-500 mb-2 line-clamp-2">{cert.description}</p>}
                                <div className="flex items-center justify-between mt-3 pt-3 border-t border-dark-600">
                                    {cert.issuerName && <span className="text-xs text-gray-600">{cert.issuerName}</span>}
                                    {cert.averageRating > 0 && (
                                        <span className="text-yellow-400 text-sm">
                                            {'★'.repeat(Math.round(cert.averageRating))}
                                            <span className="text-gray-600 text-xs mr-1">({cert.evaluationCount})</span>
                                        </span>
                                    )}
                                </div>
                            </div>
                        ))}
                    </div>
                )}
            </main>
        </div>
    )
}
