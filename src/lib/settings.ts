import { useCallback, useEffect, useMemo, useState } from 'react'

export type Settings = {
  title: string
  subtitle: string
  targetMillis: number
  startMillis: number | null
  updatedAtMillis: number | null
}

export type SyncStatus = 'connecting' | 'live' | 'offline'

const CONFIG_URL = `${import.meta.env.BASE_URL}config.json`
const CACHE_KEY = 'countdown.settings.v1'
const OVERRIDE_KEY = 'countdown.override.v1'
const REFRESH_MS = 60_000

/** Used before the first fetch succeeds, or when config.json is unreadable. */
export const FALLBACK_SETTINGS: Settings = {
  title: 'العد التنازلي',
  subtitle: 'الوقت المتبقي حتى الموعد',
  targetMillis: Date.now() + 30 * 24 * 60 * 60 * 1000,
  startMillis: null,
  updatedAtMillis: null,
}

/** Accepts a number of milliseconds or an ISO-8601 string. */
export function toMillis(value: unknown): number | null {
  if (value === null || value === undefined) return null
  if (typeof value === 'number' && Number.isFinite(value)) return value
  if (typeof value === 'string' && value.trim()) {
    const parsed = Date.parse(value)
    return Number.isNaN(parsed) ? null : parsed
  }
  return null
}

export function parseSettings(data: unknown): Settings | null {
  if (!data || typeof data !== 'object') return null
  const record = data as Record<string, unknown>
  const targetMillis = toMillis(record.targetDate ?? record.target)
  if (targetMillis === null) return null

  const title = typeof record.title === 'string' ? record.title.trim() : ''
  const subtitle = typeof record.subtitle === 'string' ? record.subtitle.trim() : ''

  return {
    title: title || FALLBACK_SETTINGS.title,
    subtitle,
    targetMillis,
    startMillis: toMillis(record.startDate),
    updatedAtMillis: toMillis(record.updatedAt),
  }
}

function readCache(): Settings | null {
  try {
    const raw = localStorage.getItem(CACHE_KEY)
    if (!raw) return null
    const parsed = JSON.parse(raw) as Settings
    return typeof parsed.targetMillis === 'number' ? parsed : null
  } catch {
    return null
  }
}

function writeCache(settings: Settings) {
  try {
    localStorage.setItem(CACHE_KEY, JSON.stringify(settings))
  } catch {
    /* storage may be unavailable in private mode */
  }
}

function readOverride(): number | null {
  try {
    const raw = localStorage.getItem(OVERRIDE_KEY)
    const value = raw ? Number(raw) : Number.NaN
    return Number.isFinite(value) && value > 0 ? value : null
  } catch {
    return null
  }
}

function persistOverride(millis: number | null) {
  try {
    if (millis === null) localStorage.removeItem(OVERRIDE_KEY)
    else localStorage.setItem(OVERRIDE_KEY, String(millis))
  } catch {
    /* ignore */
  }
}

async function fetchSettings(): Promise<Settings> {
  const response = await fetch(`${CONFIG_URL}?t=${Date.now()}`, { cache: 'no-store' })
  if (!response.ok) throw new Error(`config.json → HTTP ${response.status}`)
  const parsed = parseSettings(await response.json())
  if (!parsed) throw new Error('config.json is missing targetDate')
  return parsed
}

export function useSettings() {
  const [base, setBase] = useState<Settings>(() => readCache() ?? FALLBACK_SETTINGS)
  const [override, setOverrideState] = useState<number | null>(() => readOverride())
  const [status, setStatus] = useState<SyncStatus>('connecting')

  const settings = useMemo<Settings>(
    () => (override ? { ...base, targetMillis: override } : base),
    [base, override],
  )

  const setOverride = useCallback((millis: number | null) => {
    setOverrideState(millis)
    persistOverride(millis)
  }, [])

  const refresh = useCallback(async () => {
    try {
      const next = await fetchSettings()
      setBase(next)
      writeCache(next)
      setStatus('live')
    } catch {
      setStatus('offline')
    }
  }, [])

  useEffect(() => {
    void refresh()

    const timer = window.setInterval(() => void refresh(), REFRESH_MS)
    const onVisible = () => {
      if (document.visibilityState === 'visible') void refresh()
    }
    document.addEventListener('visibilitychange', onVisible)

    return () => {
      window.clearInterval(timer)
      document.removeEventListener('visibilitychange', onVisible)
    }
  }, [refresh])

  return {
    settings,
    status,
    refresh,
    hasOverride: override !== null,
    baseTargetMillis: base.targetMillis,
    setOverride,
  }
}
