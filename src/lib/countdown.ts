export type Remaining = {
  totalMillis: number
  days: number
  hours: number
  minutes: number
  seconds: number
  finished: boolean
}

/** Splits the distance to a target date into days / hours / minutes / seconds. */
export function getRemaining(targetMillis: number, now: number = Date.now()): Remaining {
  const totalMillis = targetMillis - now
  let rest = Math.floor(Math.abs(totalMillis) / 1000)

  const days = Math.floor(rest / 86400)
  rest -= days * 86400
  const hours = Math.floor(rest / 3600)
  rest -= hours * 3600
  const minutes = Math.floor(rest / 60)
  const seconds = rest - minutes * 60

  return { totalMillis, days, hours, minutes, seconds, finished: totalMillis <= 0 }
}

export function twoDigits(value: number): string {
  return value < 10 ? `0${value}` : String(value)
}

export function formatArabicDate(millis: number): string {
  return new Intl.DateTimeFormat('ar-EG-u-nu-latn', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    year: 'numeric',
  }).format(new Date(millis))
}

export function formatArabicDateTime(millis: number): string {
  return new Intl.DateTimeFormat('ar-EG-u-nu-latn', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    year: 'numeric',
    hour: 'numeric',
    minute: '2-digit',
  }).format(new Date(millis))
}

/** 0…1 progress between two timestamps, or null when it cannot be computed. */
export function getProgress(
  startMillis: number | null,
  targetMillis: number,
  now: number = Date.now(),
): number | null {
  if (startMillis === null) return null
  const span = targetMillis - startMillis
  if (span <= 0) return null
  const ratio = (now - startMillis) / span
  return Math.min(1, Math.max(0, ratio))
}
