/** Background visuals that fill up while the countdown runs. */

export type VisualId = 'off' | 'dots' | 'bars' | 'ring' | 'sparkle' | 'water'

export const VISUAL_IDS: VisualId[] = ['off', 'dots', 'bars', 'ring', 'sparkle', 'water']

export type StepId = 'second' | 'minute' | 'hour' | 'day'

export const STEP_IDS: StepId[] = ['second', 'minute', 'hour', 'day']

export const STEP_MS: Record<StepId, number> = {
  second: 1_000,
  minute: 60_000,
  hour: 3_600_000,
  day: 86_400_000,
}

/** The last year is used when the config has no start date. */
const DEFAULT_SPAN_MS = 365 * STEP_MS.day

/**
 * Marks are counted exactly: one mark per second / minute / hour / day, with no
 * scaling. A year of seconds is 31,536,000 marks and the renderer keeps up by
 * switching from crisp dots to a dense canvas field.
 */
export type Fill = {
  /** Marks that have passed. */
  filled: number
  /** Total marks in the countdown. */
  total: number
  /** Elapsed share of the countdown, 0…1. */
  ratio: number
}

export function getFill(
  startMillis: number | null,
  targetMillis: number,
  now: number,
  step: StepId,
): Fill {
  const span =
    startMillis !== null && targetMillis > startMillis
      ? targetMillis - startMillis
      : DEFAULT_SPAN_MS
  const began = startMillis ?? targetMillis - span
  const elapsed = Math.min(span, Math.max(0, now - began))
  const ratio = span > 0 ? elapsed / span : 0
  const unit = STEP_MS[step]
  const total = Math.max(1, Math.floor(span / unit))
  const filled = Math.min(total, Math.floor(elapsed / unit))

  return { filled, total, ratio }
}
