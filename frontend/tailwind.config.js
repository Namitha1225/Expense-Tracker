/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      fontFamily: {
        sans: ['Inter', 'system-ui', '-apple-system', 'sans-serif'],
      },
      colors: {
        surface: {
          950: '#070A12',
          900: '#0D111C',
          850: '#131926',
          800: '#1B2335',
        },
      },
    },
  },
  plugins: [],
};
