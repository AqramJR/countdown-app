/** Time units and the different ways the remaining time can be broken down. */

export type Unit = 'year' | 'month' | 'week' | 'day' | 'hour' | 'minute' | 'second'

export type FormatId =
  | 'years'
  | 'months'
  | 'weeks'
  | 'days'
  | 'hours'
  | 'minutes'
  | 'seconds'
  | 'yearsMonths'
  | 'monthsWeeks'
  | 'weeksDays'
  | 'daysHours'
  | 'hoursMinutes'
  | 'minutesSeconds'
  | 'yearsToSeconds'
  | 'monthsToSeconds'
  | 'weeksToSeconds'
  | 'daysToSeconds'
  | 'hoursToSeconds'

export const FORMAT_IDS: FormatId[] = [
  'years',
  'months',
  'weeks',
  'days',
  'hours',
  'minutes',
  'seconds',
  'yearsMonths',
  'monthsWeeks',
  'weeksDays',
  'daysHours',
  'hoursMinutes',
  'minutesSeconds',
  'yearsToSeconds',
  'monthsToSeconds',
  'weeksToSeconds',
  'daysToSeconds',
  'hoursToSeconds',
]

/** The units a format renders, in display order. */
export const FORMAT_UNITS: Record<FormatId, Unit[]> = {
  years: ['year'],
  months: ['month'],
  weeks: ['week'],
  days: ['day'],
  hours: ['hour'],
  minutes: ['minute'],
  seconds: ['second'],
  yearsMonths: ['year', 'month'],
  monthsWeeks: ['month', 'week'],
  weeksDays: ['week', 'day'],
  daysHours: ['day', 'hour'],
  hoursMinutes: ['hour', 'minute'],
  minutesSeconds: ['minute', 'second'],
  yearsToSeconds: ['year', 'month', 'week', 'day', 'hour', 'minute', 'second'],
  monthsToSeconds: ['month', 'week', 'day', 'hour', 'minute', 'second'],
  weeksToSeconds: ['week', 'day', 'hour', 'minute', 'second'],
  daysToSeconds: ['day', 'hour', 'minute', 'second'],
  hoursToSeconds: ['hour', 'minute', 'second'],
}

export type Part = {
  unit: Unit
  value: number
}

const MS_SECOND = 1_000
const MS_MINUTE = 60 * MS_SECOND
const MS_HOUR = 60 * MS_MINUTE
const MS_DAY = 24 * MS_HOUR
const MS_WEEK = 7 * MS_DAY

/** Average Gregorian month / year, used for the single-unit views. */
const MS_MONTH = 30.436_875 * MS_DAY
const MS_YEAR = 365.242_5 * MS_DAY

const UNIT_MS: Record<Unit, number> = {
  year: MS_YEAR,
  month: MS_MONTH,
  week: MS_WEEK,
  day: MS_DAY,
  hour: MS_HOUR,
  minute: MS_MINUTE,
  second: MS_SECOND,
}

function addMonths(fromMs: number, months: number): number {
  const date = new Date(fromMs)
  const day = date.getDate()
  date.setDate(1)
  date.setMonth(date.getMonth() + months)
  const lastDay = new Date(date.getFullYear(), date.getMonth() + 1, 0).getDate()
  date.setDate(Math.min(day, lastDay))
  return date.getTime()
}

/** Whole calendar months between two instants (0 when the target is in the past). */
function calendarMonths(fromMs: number, toMs: number): number {
  const from = new Date(fromMs)
  const to = new Date(toMs)
  let months = (to.getFullYear() - from.getFullYear()) * 12 + (to.getMonth() - from.getMonth())
  if (months > 0 && addMonths(fromMs, months) > toMs) months -= 1
  return Math.max(0, months)
}

/**
 * Drops leading zeros so "0 years 9 months" reads "9 months". The remaining
 * parts are always kept, even when they are zero.
 */
export function trimLeadingZero(parts: Part[]): Part[] {
  let start = 0
  while (start < parts.length - 1 && parts[start].value === 0) start += 1
  return start === 0 ? parts : parts.slice(start)
}

/**
 * Walks the requested units in order: calendar months for years/months, then
 * the leftover time in weeks / days / hours / minutes / seconds.
 */
function cascade(units: Unit[], fromMs: number, toMs: number): Part[] {
  const parts: Part[] = []
  let cursor = fromMs
  let index = 0

  if (units[0] === 'year' || units[0] === 'month') {
    const months = calendarMonths(fromMs, toMs)
    if (units[0] === 'year') {
      parts.push({ unit: 'year', value: Math.floor(months / 12) })
      index = 1
      if (units[1] === 'month') {
        parts.push({ unit: 'month', value: months % 12 })
        index = 2
      }
    } else {
      parts.push({ unit: 'month', value: months })
      index = 1
    }
    cursor = addMonths(fromMs, months)
  }

  let rest = Math.max(0, toMs - cursor)
  for (; index < units.length; index += 1) {
    const unit = units[index]
    const size = UNIT_MS[unit]
    const value = Math.floor(rest / size)
    parts.push({ unit, value })
    rest -= value * size
  }

  return parts
}

/**
 * Breaks the remaining time into the units requested by `format`.
 * Everything is clamped at zero once the target date has passed.
 */
export function getParts(targetMillis: number, now: number, format: FormatId): Part[] {
  const units = FORMAT_UNITS[format]
  const diff = Math.max(0, targetMillis - now)

  if (diff <= 0) return units.map((unit) => ({ unit, value: 0 }))
  if (units.length === 1) return [{ unit: units[0], value: Math.floor(diff / UNIT_MS[units[0]]) }]

  return cascade(units, now, targetMillis)
}
