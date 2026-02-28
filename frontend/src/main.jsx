import React from 'react'
import ReactDOM from 'react-dom/client'
import App from './App.jsx'
import './index.css'
import { Toaster } from 'react-hot-toast'

ReactDOM.createRoot(document.getElementById('root')).render(
    <React.StrictMode>
        <App />
        <Toaster
            position="bottom-left"
            toastOptions={{
                style: {
                    background: '#1c2333',
                    color: '#f3f4f6',
                    border: '1px solid #21262d',
                    fontFamily: 'Tajawal, sans-serif',
                    direction: 'rtl',
                },
                success: { iconTheme: { primary: '#0ea5e9', secondary: '#fff' } },
            }}
        />
    </React.StrictMode>,
)
