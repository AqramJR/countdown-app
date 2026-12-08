import { useCallback, useEffect, useState } from 'react'
import { STRINGS, LOCALES, LOCALE_DIR, type Locale } from './i18n'
import { FORMAT_IDS, type FormatId } from './formats'
import { THEME_IDS, THEME_COLOR, type ThemeId } from './themes'
import { STEP_IDS, VISUAL_IDS, type StepId, type VisualId } from './visuals'

export type Prefs = {
  locale: Locale
  theme: ThemeId
  view: FormatId
  copy: FormatId
  visual: VisualId
  step: StepId
}

const STORAGE_KEY = 'countdown.prefs.v1'

export const DEFAULT_PREFS: Prefs = {
  locale: 'en',
  theme: 'midnight',
  view: 'days',
  copy: 'days',
  visual: 'dots',
  step: 'day',
}

function oneOf<T extends string>(list: readonly T[], value: unknown, fallback: T): T {
  return list.includes(value as T) ? (value as T) : fallback
}

function readPrefs(): Prefs {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) return DEFAULT_PREFS
    const data = JSON.parse(raw) as Partial<Prefs>
    return {
      locale: oneOf(LOCALES, data.locale, DEFAULT_PREFS.locale),
      theme: oneOf(THEME_IDS, data.theme, DEFAULT_PREFS.theme),
      view: oneOf(FORMAT_IDS, data.view, DEFAULT_PREFS.view),
      copy: oneOf(FORMAT_IDS, data.copy, DEFAULT_PREFS.copy),
      visual: oneOf(VISUAL_IDS, data.visual, DEFAULT_PREFS.visual),
      step: oneOf(STEP_IDS, data.step, DEFAULT_PREFS.step),
    }
  } catch {
    return DEFAULT_PREFS
  }
}

export function usePrefs() {
  const [prefs, setPrefs] = useState<Prefs>(readPrefs)

  const setPref = useCallback(<K extends keyof Prefs>(key: K, value: Prefs[K]) => {
    setPrefs((prev) => {
      const next = { ...prev, [key]: value }
      try {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(next))
      } catch {
        /* private mode */
      }
      return next
    })
  }, [])

  useEffect(() => {
    const root = document.documentElement
    root.lang = prefs.locale
    root.dir = LOCALE_DIR[prefs.locale]
    root.dataset.theme = prefs.theme
    document.title = STRINGS[prefs.locale].appTitle

    const meta = document.querySelector('meta[name="theme-color"]')
    if (meta) meta.setAttribute('content', THEME_COLOR[prefs.theme])
  }, [prefs])

  return { prefs, setPref }
}
