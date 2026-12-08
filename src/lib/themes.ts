/** Visual themes. Each id maps to a `[data-theme]` block in `styles/app.css`. */

export type ThemeId = 'midnight' | 'aurora' | 'sunset' | 'nord' | 'daylight' | 'sakura'

export const THEME_IDS: ThemeId[] = [
  'midnight',
  'aurora',
  'sunset',
  'nord',
  'daylight',
  'sakura',
]

/** Browser chrome colour (address bar) per theme. */
export const THEME_COLOR: Record<ThemeId, string> = {
  midnight: '#05060f',
  aurora: '#04120f',
  sunset: '#14060a',
  nord: '#060b14',
  daylight: '#eef2fb',
  sakura: '#fdf2f8',
}

/** Two accent colours per theme, used for the picker chips. */
export const THEME_SWATCH: Record<ThemeId, [string, string]> = {
  midnight: ['#7dd3fc', '#c084fc'],
  aurora: ['#5eead4', '#a3e635'],
  sunset: ['#fdba74', '#f472b6'],
  nord: ['#93c5fd', '#67e8f9'],
  daylight: ['#4f46e5', '#0ea5e9'],
  sakura: ['#db2777', '#a855f7'],
}
