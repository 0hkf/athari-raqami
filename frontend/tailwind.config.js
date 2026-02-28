/** @type {import('tailwindcss').Config} */
export default {
    content: [
        "./index.html",
        "./src/**/*.{js,ts,jsx,tsx}",
    ],
    theme: {
        extend: {
            fontFamily: {
                arabic: ['Tajawal', 'sans-serif'],
            },
            colors: {
                primary: {
                    50: '#f0f9ff',
                    100: '#e0f2fe',
                    200: '#bae6fd',
                    300: '#7dd3fc',
                    400: '#38bdf8',
                    500: '#0ea5e9',
                    600: '#0284c7',
                    700: '#0369a1',
                    800: '#075985',
                    900: '#0c4a6e',
                },
                accent: {
                    light: '#a78bfa',
                    DEFAULT: '#7c3aed',
                    dark: '#5b21b6',
                },
                dark: {
                    900: '#0d1117',
                    800: '#161b22',
                    700: '#1c2333',
                    600: '#21262d',
                    500: '#2d333b',
                }
            },
        },
    },
    plugins: [],
}
