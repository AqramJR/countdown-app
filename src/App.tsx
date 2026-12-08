import { useCallback, useEffect, useMemo, useState } from 'react'
import { FORMAT_IDS, getParts, trimLeadingZero } from './lib/formats'
import { getProgress } from './lib/countdown'
import {
  LOCALES,
  LOCALE_NAMES,
  STRINGS,
  describeParts,
  formatDate,
  formatNumber,
  unitLabel,
  type Strings,
} from './lib/i18n'
import { usePrefs } from './lib/prefs'
import { useSettings, type SyncStatus } from './lib/settings'
import { THEME_IDS, THEME_SWATCH, type ThemeId } from './lib/themes'
import { STEP_IDS, VISUAL_IDS, getFill, type StepId, type VisualId } from './lib/visuals'
import VisualLayer from './VisualLayer'

type InstallPromptEvent = Event & {
  prompt: () => Promise<void>
  userChoice: Promise<{ outcome: 'accepted' | 'dismissed' }>
}

function useNow(intervalMs = 500): number {
  const [now, setNow] = useState(() => Date.now())
  useEffect(() => {
    const id = window.setInterval(() => setNow(Date.now()), intervalMs)
    return () => window.clearInterval(id)
  }, [intervalMs])
  return now
}

function toDateInputValue(millis: number): string {
  const date = new Date(millis)
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${date.getFullYear()}-${month}-${day}`
}

function fromDateInputValue(value: string): number | null {
  const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(value)
  if (!match) return null
  const [, year, month, day] = match
  const date = new Date(Number(year), Number(month) - 1, Number(day), 0, 0, 0, 0)
  return Number.isNaN(date.getTime()) ? null : date.getTime()
}

/** Clipboard API with a fallback for browsers that block it (http, unfocused docs). */
async function writeClipboard(text: string): Promise<void> {
  try {
    if (navigator.clipboard?.writeText) {
      await navigator.clipboard.writeText(text)
      return
    }
  } catch {
    /* fall through to the legacy path */
  }

  const area = document.createElement('textarea')
  area.value = text
  area.setAttribute('readonly', '')
  area.style.position = 'fixed'
  area.style.top = '0'
  area.style.opacity = '0'
  document.body.appendChild(area)
  area.focus()
  area.select()
  area.setSelectionRange(0, text.length)
  const ok = document.execCommand('copy')
  document.body.removeChild(area)
  if (!ok) throw new Error('copy failed')
}

function GearIcon() {
  return (
    <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true">
      <path
        fill="currentColor"
        d="M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58a.49.49 0 0 0 .12-.61l-1.92-3.32a.48.48 0 0 0-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54a.48.48 0 0 0-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96a.48.48 0 0 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.09.63-.09.94s.02.64.07.94l-2.03 1.58a.49.49 0 0 0-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32a.49.49 0 0 0-.12-.61l-2.03-1.58zM12 15.6a3.6 3.6 0 1 1 0-7.2 3.6 3.6 0 0 1 0 7.2z"
      />
    </svg>
  )
}

function CopyIcon() {
  return (
    <svg viewBox="0 0 24 24" width="16" height="16" aria-hidden="true">
      <path
        fill="none"
        stroke="currentColor"
        strokeWidth="1.9"
        strokeLinecap="round"
        strokeLinejoin="round"
        d="M9 5.5A2.5 2.5 0 0 1 11.5 3h6A2.5 2.5 0 0 1 20 5.5v6A2.5 2.5 0 0 1 17.5 14H11.5A2.5 2.5 0 0 1 9 11.5v-6Z"
      />
      <path
        fill="none"
        stroke="currentColor"
        strokeWidth="1.9"
        strokeLinecap="round"
        strokeLinejoin="round"
        d="M15 17.5v1A2.5 2.5 0 0 1 12.5 21h-6A2.5 2.5 0 0 1 4 18.5v-6A2.5 2.5 0 0 1 6.5 10h1"
      />
    </svg>
  )
}

/* `as const` keeps the literal keys, so `strings[...]` resolves to a string
   instead of the union of every value type in `Strings`. */
const VISUAL_LABEL = {
  off: 'visualOff',
  dots: 'visualDots',
  bars: 'visualBars',
  ring: 'visualRing',
  sparkle: 'visualSparkle',
  water: 'visualWater',
} as const satisfies Record<VisualId, keyof Strings>

const STEP_LABEL = {
  second: 'stepSecond',
  minute: 'stepMinute',
  hour: 'stepHour',
  day: 'stepDay',
} as const satisfies Record<StepId, keyof Strings>

export default function App() {
  const { settings, status, hasOverride, baseTargetMillis, setOverride } = useSettings()
  const { prefs, setPref } = usePrefs()
  const strings = STRINGS[prefs.locale]

  const now = useNow()
  const [installPrompt, setInstallPrompt] = useState<InstallPromptEvent | null>(null)
  const [settingsOpen, setSettingsOpen] = useState(false)
  const [draftDate, setDraftDate] = useState('')
  const [toast, setToast] = useState<string | null>(null)

  const finished = settings.targetMillis <= now
  const parts = useMemo(
    () => trimLeadingZero(getParts(settings.targetMillis, now, prefs.view)),
    [settings.targetMillis, now, prefs.view],
  )
  const progress = useMemo(
    () => getProgress(settings.startMillis, settings.targetMillis, now),
    [settings.startMillis, settings.targetMillis, now],
  )

  const copyText = useMemo(
    () =>
      describeParts(trimLeadingZero(getParts(settings.targetMillis, now, prefs.copy)), prefs.locale),
    [settings.targetMillis, now, prefs.copy, prefs.locale],
  )

  const fill = useMemo(
    () => getFill(settings.startMillis, settings.targetMillis, now, prefs.step),
    [settings.startMillis, settings.targetMillis, now, prefs.step],
  )

  const showToast = useCallback((message: string) => {
    setToast(message)
    window.setTimeout(() => setToast((current) => (current === message ? null : current)), 1800)
  }, [])

  const copy = useCallback(async () => {
    try {
      await writeClipboard(copyText)
      showToast(strings.copied)
    } catch {
      showToast(strings.copyFailed)
    }
  }, [copyText, showToast, strings.copied, strings.copyFailed])

  useEffect(() => {
    const onPrompt = (event: Event) => {
      event.preventDefault()
      setInstallPrompt(event as InstallPromptEvent)
    }
    const onInstalled = () => setInstallPrompt(null)
    window.addEventListener('beforeinstallprompt', onPrompt)
    window.addEventListener('appinstalled', onInstalled)
    return () => {
      window.removeEventListener('beforeinstallprompt', onPrompt)
      window.removeEventListener('appinstalled', onInstalled)
    }
  }, [])

  useEffect(() => {
    if (!settingsOpen) return
    const onKey = (event: KeyboardEvent) => {
      if (event.key === 'Escape') setSettingsOpen(false)
    }
    document.addEventListener('keydown', onKey)
    return () => document.removeEventListener('keydown', onKey)
  }, [settingsOpen])

  const openSettings = () => {
    setDraftDate(toDateInputValue(settings.targetMillis))
    setSettingsOpen(true)
  }

  const install = async () => {
    if (!installPrompt) return
    await installPrompt.prompt()
    await installPrompt.userChoice
    setInstallPrompt(null)
  }

  const saveDate = () => {
    const millis = fromDateInputValue(draftDate)
    if (millis === null) return
    setOverride(millis)
    setSettingsOpen(false)
  }

  const resetDate = () => {
    setOverride(null)
    setDraftDate(toDateInputValue(baseTargetMillis))
  }

  const statusLabel: Record<SyncStatus, string> = {
    connecting: strings.connecting,
    live: strings.live,
    offline: strings.offline,
  }

  const longest = Math.max(...parts.map((part) => formatNumber(part.value, prefs.locale).length))

  return (
    <div className="app">
      <div className="glow glow-a" aria-hidden="true" />
      <div className="glow glow-b" aria-hidden="true" />
      <VisualLayer visual={prefs.visual} fill={fill} />

      <main className="shell">
        <header className="topbar">
          <span className={`status status-${status}`}>
            <i className="dot" aria-hidden="true" />
            {statusLabel[status]}
          </span>

          <div className="topbar-actions">
            {installPrompt ? (
              <button type="button" className="ghost-btn" onClick={install}>
                {strings.installSite}
              </button>
            ) : null}
            <button
              type="button"
              className="icon-btn"
              onClick={openSettings}
              aria-label={strings.settings}
            >
              <GearIcon />
            </button>
          </div>
        </header>

        <section className="hero">
          <h1>{strings.appTitle}</h1>
          <p>{strings.appSubtitle}</p>
        </section>

        {finished ? (
          <section className="done">
            <span className="done-emoji" aria-hidden="true">
              🎉
            </span>
            <span>{strings.finished}</span>
            <span className="done-sub">{formatDate(settings.targetMillis, prefs.locale)}</span>
          </section>
        ) : (
          <section
            className={`display${
              parts.length > 2 ? ' is-multi' : parts.length > 1 ? ' is-pair' : ' is-single'
            }${longest > 7 ? ' is-long' : ''}`}
          >
            {parts.map((part) => (
              <div className="display-part" key={part.unit}>
                <span className="display-num">
                  {formatNumber(part.value, prefs.locale)}
                </span>
                <span className="display-unit">
                  {unitLabel(prefs.locale, part.unit, part.value)}
                </span>
              </div>
            ))}
            <span className="display-sub">{strings.remainingUntil}</span>
          </section>
        )}

        {!finished ? (
          <button type="button" className="copy-btn" onClick={() => void copy()}>
            <CopyIcon />
            {strings.copy}
          </button>
        ) : null}

        {!finished && prefs.visual !== 'off' ? (
          <p className="fill-caption">
            <span className="fill-dot" aria-hidden="true" />
            {prefs.visual === 'ring' || prefs.visual === 'water' ? (
              strings.filledLabel
            ) : (
              <>
                {formatNumber(fill.filled, prefs.locale)} /{' '}
                {formatNumber(fill.total, prefs.locale)}{' '}
                {unitLabel(prefs.locale, prefs.step, fill.total)}
              </>
            )}
            <span className="fill-count">
              {formatNumber(Math.round(fill.ratio * 100), prefs.locale)}%
            </span>
          </p>
        ) : null}

        <section className="download-card">
          <span className="download-icon" aria-hidden="true">
            🤖
          </span>
          <div className="download-text">
            <strong>{strings.downloadTitle}</strong>
            <span>{strings.downloadSub}</span>
          </div>
          <a
            className="download-btn"
            href={`${import.meta.env.BASE_URL}download/countdown-app.zip`}
            download="countdown-app.apk"
          >
            {strings.downloadBtn}
          </a>
        </section>
        <p className="download-note">{strings.downloadNote}</p>

        <footer className="foot">
          <div className="date-row">
            <div className="date-pill">
              <span aria-hidden="true">📅</span>
              {formatDate(settings.targetMillis, prefs.locale)}
            </div>
            {hasOverride ? <span className="badge">{strings.customBadge}</span> : null}
          </div>

          {progress !== null && !finished ? (
            <div className="progress" role="presentation">
              <span style={{ width: `${(progress * 100).toFixed(1)}%` }} />
            </div>
          ) : null}

          <p className="hint">{strings.hint}</p>
        </footer>
      </main>

      {toast ? (
        <div className="toast" role="status">
          {toast}
        </div>
      ) : null}

      {settingsOpen ? (
        <div className="sheet-backdrop" onClick={() => setSettingsOpen(false)}>
          <div
            className="sheet"
            role="dialog"
            aria-modal="true"
            aria-label={strings.settings}
            onClick={(event) => event.stopPropagation()}
          >
            <div className="sheet-head">
              <h2>{strings.settings}</h2>
              <button
                type="button"
                className="icon-btn"
                onClick={() => setSettingsOpen(false)}
                aria-label={strings.close}
              >
                ✕
              </button>
            </div>

            <p className="sheet-note">{strings.settingsNote}</p>

            <label className="field">
              <span>{strings.dateLabel}</span>
              <input
                type="date"
                value={draftDate}
                onChange={(event) => setDraftDate(event.target.value)}
              />
            </label>

            <label className="field">
              <span>{strings.viewLabel}</span>
              <select
                value={prefs.view}
                onChange={(event) =>
                  setPref('view', event.target.value as (typeof FORMAT_IDS)[number])
                }
              >
                {FORMAT_IDS.map((id) => (
                  <option key={id} value={id}>
                    {strings.formats[id]}
                  </option>
                ))}
              </select>
            </label>

            <label className="field">
              <span>{strings.copyLabel}</span>
              <select
                value={prefs.copy}
                onChange={(event) =>
                  setPref('copy', event.target.value as (typeof FORMAT_IDS)[number])
                }
              >
                {FORMAT_IDS.map((id) => (
                  <option key={id} value={id}>
                    {strings.formats[id]}
                  </option>
                ))}
              </select>
            </label>
            <p className="field-preview">{copyText}</p>

            <label className="field">
              <span>{strings.languageLabel}</span>
              <select
                value={prefs.locale}
                onChange={(event) =>
                  setPref('locale', event.target.value as (typeof LOCALES)[number])
                }
              >
                {LOCALES.map((code) => (
                  <option key={code} value={code}>
                    {LOCALE_NAMES[code]}
                  </option>
                ))}
              </select>
            </label>

            <div className="field">
              <span>{strings.themeLabel}</span>
              <div className="theme-grid" role="radiogroup" aria-label={strings.themeLabel}>
                {THEME_IDS.map((id: ThemeId) => (
                  <button
                    key={id}
                    type="button"
                    role="radio"
                    aria-checked={prefs.theme === id}
                    className={`theme-chip${prefs.theme === id ? ' is-active' : ''}`}
                    onClick={() => setPref('theme', id)}
                  >
                    <span
                      className="theme-swatch"
                      style={{
                        background: `linear-gradient(135deg, ${THEME_SWATCH[id][0]}, ${THEME_SWATCH[id][1]})`,
                      }}
                      aria-hidden="true"
                    />
                    {strings.themes[id]}
                  </button>
                ))}
              </div>
            </div>

            <div className="field">
              <span>{strings.visualLabel}</span>
              <div className="theme-grid" role="radiogroup" aria-label={strings.visualLabel}>
                {VISUAL_IDS.map((id: VisualId) => (
                  <button
                    key={id}
                    type="button"
                    role="radio"
                    aria-checked={prefs.visual === id}
                    className={`theme-chip${prefs.visual === id ? ' is-active' : ''}`}
                    onClick={() => setPref('visual', id)}
                  >
                    <span className={`visual-swatch visual-swatch-${id}`} aria-hidden="true" />
                    {strings[VISUAL_LABEL[id]]}
                  </button>
                ))}
              </div>
            </div>

            <label className="field">
              <span>{strings.stepLabel}</span>
              <select
                value={prefs.step}
                onChange={(event) => setPref('step', event.target.value as StepId)}
              >
                {STEP_IDS.map((id) => (
                  <option key={id} value={id}>
                    {strings[STEP_LABEL[id]]}
                  </option>
                ))}
              </select>
            </label>

            <div className="sheet-actions">
              {hasOverride ? (
                <button type="button" className="ghost-btn" onClick={resetDate}>
                  {strings.resetDate}
                </button>
              ) : null}
              <button type="button" className="primary-btn" onClick={saveDate}>
                {strings.save}
              </button>
            </div>
          </div>
        </div>
      ) : null}
    </div>
  )
}
