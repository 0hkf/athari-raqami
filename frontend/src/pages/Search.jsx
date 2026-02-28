import { useState } from 'react'
import { Link } from 'react-router-dom'
import Navbar from '../components/Navbar'
import { searchApi } from '../api/evaluationApi'
import { FiSearch, FiUser, FiHome, FiAward } from 'react-icons/fi'

export default function Search() {
    const [query, setQuery] = useState('')
    const [tab, setTab] = useState('teachers')
    const [results, setResults] = useState([])
    const [loading, setLoading] = useState(false)

    const handleSearch = async (e) => {
        e.preventDefault()
        if (!query.trim()) return
        setLoading(true)
        try {
            if (tab === 'teachers') {
                const { data } = await searchApi.teachers(query)
                setResults(data)
            } else {
                const { data } = await searchApi.schools(query)
                setResults(data.map(s => ({ schoolName: s })))
            }
        } finally { setLoading(false) }
    }

    return (
        <div className="min-h-screen bg-dark-900">
            <Navbar />
            <main className="max-w-4xl mx-auto px-6 py-8">
                <h1 className="page-title mb-2">البحث</h1>
                <p className="text-gray-500 mb-8">ابحثي عن معلمات أو مدارس</p>

                {/* Search Bar */}
                <form onSubmit={handleSearch} className="flex gap-3 mb-6">
                    <div className="flex-1 relative">
                        <FiSearch className="absolute right-4 top-1/2 -translate-y-1/2 text-gray-500" />
                        <input
                            type="text"
                            placeholder={tab === 'teachers' ? 'ابحثي عن معلمة باسمها أو مدرستها...' : 'ابحثي عن مدرسة...'}
                            className="input-field pr-12"
                            value={query}
                            onChange={(e) => setQuery(e.target.value)}
                        />
                    </div>
                    <button type="submit" className="btn-primary px-8" disabled={loading}>
                        {loading ? '...' : 'بحث'}
                    </button>
                </form>

                {/* Tabs */}
                <div className="flex bg-dark-800 rounded-xl p-1 gap-1 mb-6 w-fit">
                    {[['teachers', 'المعلمات', FiUser], ['schools', 'المدارس', FiHome]].map(([key, label, Icon]) => (
                        <button key={key} onClick={() => { setTab(key); setResults([]) }}
                            className={`flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-bold transition-all ${tab === key ? 'bg-gradient-to-r from-primary-600 to-accent text-white' : 'text-gray-400 hover:text-gray-200'
                                }`}>
                            <Icon size={14} />{label}
                        </button>
                    ))}
                </div>

                {/* Results */}
                {results.length === 0 ? (
                    <div className="card text-center py-12">
                        <FiSearch size={40} className="text-gray-700 mx-auto mb-3" />
                        <p className="text-gray-500">ابدئي بكتابة اسم للبحث</p>
                    </div>
                ) : (
                    <div className="space-y-4">
                        {tab === 'teachers' ? results.map(teacher => (
                            <Link key={teacher.id} to={`/profile/${teacher.id}`}
                                className="card flex items-center gap-4 hover:border-primary-600/50 transition-all block">
                                <div className="w-12 h-12 rounded-full bg-gradient-to-br from-primary-500 to-accent flex items-center justify-center text-white font-bold text-lg flex-shrink-0">
                                    {teacher.name[0]}
                                </div>
                                <div className="flex-1">
                                    <h3 className="font-bold text-gray-100">{teacher.name}</h3>
                                    <p className="text-sm text-gray-500">{teacher.schoolName} • {teacher.educationalStage || 'معلمة'}</p>
                                </div>
                                <div className="flex items-center gap-1 text-sm text-gray-500">
                                    <FiAward size={14} />
                                    <span>{teacher.certificateCount}</span>
                                </div>
                            </Link>
                        )) : results.map((item, i) => (
                            <div key={i} className="card flex items-center gap-4">
                                <div className="w-12 h-12 rounded-full bg-dark-600 flex items-center justify-center">
                                    <FiHome size={20} className="text-primary-400" />
                                </div>
                                <div>
                                    <h3 className="font-bold text-gray-100">{item.schoolName}</h3>
                                </div>
                            </div>
                        ))}
                    </div>
                )}
            </main>
        </div>
    )
}
