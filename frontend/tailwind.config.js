/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        canvas: '#101214',
        surface: '#4C6B1F',
        'surface-alt': '#FFFFFF',
        'surface-raised': '#5A7731',
        ink: '#FFFFFF',
        bodytext: '#8C8F97',
        muted: '#505258',
        faint: '#292A2E',
        hairline: '#DDDEE1',
        brand: {
          DEFAULT: '#1868DB',
          dark: '#1558BC',
          focus: '#4688EC',
        },
        gold: '#FFC716',
        plum: '#803FA5',
        ember: '#C75300',
        success: '#22A06B',
        warning: '#E2B203',
        error: '#C9372C',
      },
      fontFamily: {
        display: ['"Charlie Display"', '"Atlassian Sans Display"', 'Inter', 'system-ui', 'sans-serif'],
        text: ['"Charlie Text"', '"Atlassian Sans"', 'Inter', 'system-ui', 'sans-serif'],
        mono: ['"Atlassian Mono"', 'SFMono-Regular', 'Menlo', 'monospace'],
      },
      borderRadius: {
        card: '20px',
      },
      boxShadow: {
        micro: 'rgb(204, 204, 204) 0px 0px 1px 0px, rgba(0, 0, 0, 0.1) 0px 5px 20px -5px',
        overlay: 'rgba(9, 30, 66, 0.31) 0px 0px 1px 0px, rgba(9, 30, 66, 0.15) 0px 8px 12px 0px',
      },
    },
  },
  plugins: [],
};
