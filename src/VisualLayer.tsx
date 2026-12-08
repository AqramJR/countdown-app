import { useEffect, useRef, useState } from 'react'
import type { Fill, VisualId } from './lib/visuals'

type Props = {
  visual: VisualId
  fill: Fill
}

const TAU = Math.PI * 2

/**
 * Above this many marks the screen cannot show every dot as a separate circle,
 * so the canvas switches to a dense dot field (one cell per mark visually).
 */
const DOT_LIMIT = 60_000

/** Deterministic pseudo-random in [0, 1). */
function hash(value: number): number {
  let x = Math.imul(value ^ 0x9e3779b9, 0x85ebca6b)
  x ^= x >>> 13
  x = Math.imul(x, 0xc2b2ae35)
  x ^= x >>> 16
  return (x >>> 0) / 4_294_967_296
}

/** Columns that make the grid as large as possible without spilling out. */
function columnsFor(count: number, width: number, height: number): number {
  const gap = Math.min(width * 0.013, 7)
  const pad = 14
  const availW = Math.max(40, width - pad * 2)
  const availH = Math.max(40, height - pad * 2)

  for (let cols = 1; cols <= count; cols += 1) {
    const cell = (availW - (cols - 1) * gap) / cols
    const rows = Math.ceil(count / cols)
    const totalH = rows * cell + (rows - 1) * gap
    if (cell > 0 && totalH <= availH) return cols
  }
  return count
}

function useViewport() {
  const [size, setSize] = useState(() => ({
    width: window.innerWidth,
    height: window.innerHeight,
  }))

  useEffect(() => {
    const update = () => setSize({ width: window.innerWidth, height: window.innerHeight })
    window.addEventListener('resize', update)
    window.addEventListener('orientationchange', update)
    return () => {
      window.removeEventListener('resize', update)
      window.removeEventListener('orientationchange', update)
    }
  }, [])

  return size
}

type Palette = { accent: string; accent2: string; text: string }

function readPalette(): Palette {
  const style = getComputedStyle(document.documentElement)
  return {
    accent: style.getPropertyValue('--accent').trim() || '#7dd3fc',
    accent2: style.getPropertyValue('--accent2').trim() || '#c084fc',
    text: style.getPropertyValue('--text').trim() || '#eef2ff',
  }
}

function mix(from: string, to: string, amount: number): string {
  // Canvas accepts color-mix in modern browsers; keep a plain fallback too.
  return `color-mix(in srgb, ${from} ${Math.round((1 - amount) * 100)}%, ${to})`
}

function dotPositions(
  visual: VisualId,
  count: number,
  width: number,
  height: number,
): { x: number; y: number; r: number }[] {
  const points: { x: number; y: number; r: number }[] = []

  if (visual === 'sparkle') {
    for (let index = 0; index < count; index += 1) {
      points.push({
        x: hash(index * 2 + 1) * width,
        y: hash(index * 2 + 2) * height,
        r: 1 + hash(index + 7) * 2.4,
      })
    }
    return points
  }

  const gap = Math.min(width * 0.013, 7)
  const pad = 14
  const cols = columnsFor(count, width, height)
  const rows = Math.ceil(count / cols)
  const cell = (width - pad * 2 - (cols - 1) * gap) / cols
  const gridH = rows * cell + (rows - 1) * gap
  const left = (width - (cols * cell + (cols - 1) * gap)) / 2
  const top = (height - gridH) / 2
  const radius = Math.max(0.6, cell * 0.42)

  for (let index = 0; index < count; index += 1) {
    const col = index % cols
    const row = Math.floor(index / cols)
    points.push({
      x: left + col * (cell + gap) + cell / 2,
      y: top + row * (cell + gap) + cell / 2,
      r: radius,
    })
  }
  return points
}

/** One path with every circle, filled once (fast even for tens of thousands). */
function paint(points: { x: number; y: number; r: number }[], color: string, ctx: CanvasRenderingContext2D) {
  if (points.length === 0) return
  ctx.fillStyle = color
  ctx.beginPath()
  for (const point of points) {
    ctx.moveTo(point.x + point.r, point.y)
    ctx.arc(point.x, point.y, point.r, 0, TAU)
  }
  ctx.fill()
}

function drawBars(
  ctx: CanvasRenderingContext2D,
  width: number,
  height: number,
  fill: Fill,
  palette: Palette,
) {
  const pad = 10
  const ratio = Math.min(1, Math.max(0, fill.ratio))

  if (fill.total <= 120) {
    const gap = 3
    const rowH = (height - pad * 2 - gap * (fill.total - 1)) / fill.total
    if (rowH <= 0) return
    for (let index = 0; index < fill.total; index += 1) {
      const bottom = height - pad - index * (rowH + gap)
      ctx.fillStyle =
        index < fill.filled
          ? mix(palette.accent, palette.accent2, index / Math.max(1, fill.total - 1))
          : mix(palette.text, 'transparent', 0.92)
      ctx.fillRect(pad, bottom - rowH, width - pad * 2, Math.max(1, rowH))
    }
    return
  }

  // Extreme counts: one bar per mark would be sub-pixel, so the stack rises
  // while keeping the same striped look.
  const usable = height - pad * 2
  const top = pad
  ctx.fillStyle = mix(palette.text, 'transparent', 0.94)
  for (let y = top; y < height - pad; y += 6) {
    ctx.fillRect(pad, y, width - pad * 2, 3)
  }
  const litH = usable * ratio
  const gradient = ctx.createLinearGradient(0, height - pad, 0, height - pad - litH)
  gradient.addColorStop(0, palette.accent)
  gradient.addColorStop(1, palette.accent2)
  ctx.fillStyle = gradient
  ctx.fillRect(pad, height - pad - litH, width - pad * 2, litH)
  ctx.fillStyle = mix(palette.text, 'transparent', 0.82)
  for (let y = top; y < height - pad; y += 6) {
    ctx.fillRect(pad, y, width - pad * 2, 1)
  }
}

function drawField(
  ctx: CanvasRenderingContext2D,
  width: number,
  height: number,
  fill: Fill,
  palette: Palette,
) {
  const cell = 4
  const cols = Math.ceil(width / cell)
  const rows = Math.ceil(height / cell)
  const ratio = Math.min(1, Math.max(0, fill.ratio))

  for (let row = 0; row < rows; row += 1) {
    for (let col = 0; col < cols; col += 1) {
      const seed = row * cols + col
      const level = hash(seed)
      if (level >= ratio) continue
      const tint = hash(seed * 7 + 3)
      const color = tint > 0.5 ? palette.accent : palette.accent2
      ctx.globalAlpha = 0.35 + (ratio - level) / Math.max(0.0001, ratio) * 0.65
      ctx.fillStyle = color
      ctx.fillRect(col * cell, row * cell, cell - 1, cell - 1)
    }
  }
  ctx.globalAlpha = 1

  // A few fresh marks light up on top, so movement is visible every tick.
  const fresh = Math.min(12, fill.filled)
  for (let index = 0; index < fresh; index += 1) {
    const seed = fill.filled * 31 + index
    const x = hash(seed) * width
    const y = hash(seed + 1) * height
    ctx.fillStyle = index === 0 ? '#ffffff' : palette.accent2
    ctx.beginPath()
    ctx.arc(x, y, index === 0 ? 3 : 2, 0, TAU)
    ctx.fill()
  }
}

/** Full-screen layer that fills up as the countdown runs down to zero. */
export default function VisualLayer({ visual, fill }: Props) {
  const viewport = useViewport()
  const canvasRef = useRef<HTMLCanvasElement | null>(null)
  const cache = useRef<{
    key: string
    filled: number
    points: { x: number; y: number; r: number }[]
  }>({ key: '', filled: 0, points: [] })
  const theme = typeof document === 'undefined' ? '' : document.documentElement.dataset.theme ?? ''

  useEffect(() => {
    const canvas = canvasRef.current
    if (!canvas || visual === 'off' || visual === 'ring' || visual === 'water') return

    const width = viewport.width
    const height = viewport.height
    const dpr = Math.min(2, window.devicePixelRatio || 1)
    const pixelWidth = Math.max(1, Math.floor(width * dpr))
    const pixelHeight = Math.max(1, Math.floor(height * dpr))
    if (canvas.width !== pixelWidth || canvas.height !== pixelHeight) {
      canvas.width = pixelWidth
      canvas.height = pixelHeight
      cache.current = { key: '', filled: 0, points: [] }
    }
    const ctx = canvas.getContext('2d')
    if (!ctx) return
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0)

    const palette = readPalette()

    if (visual === 'bars') {
      ctx.clearRect(0, 0, width, height)
      drawBars(ctx, width, height, fill, palette)
      return
    }

    if (fill.total > DOT_LIMIT) {
      ctx.clearRect(0, 0, width, height)
      drawField(ctx, width, height, fill, palette)
      cache.current = { key: '', filled: fill.filled, points: [] }
      return
    }

    const key = [visual, fill.total, width, height, theme].join('|')
    const sameGrid = cache.current.key === key && cache.current.points.length === fill.total
    const points = sameGrid
      ? cache.current.points
      : dotPositions(visual, fill.total, width, height)

    const dim = mix(palette.text, 'transparent', 0.91)

    if (!sameGrid || fill.filled < cache.current.filled) {
      ctx.clearRect(0, 0, width, height)
      paint(points, dim, ctx)
      paint(points.slice(0, fill.filled), palette.accent, ctx)
      cache.current = { key, filled: fill.filled, points }
      return
    }

    if (fill.filled > cache.current.filled) {
      paint(points.slice(cache.current.filled, fill.filled), palette.accent2, ctx)
      cache.current = { key, filled: fill.filled, points }
    }
  }, [visual, fill, viewport.width, viewport.height, theme])

  if (visual === 'off') return null

  if (visual === 'ring') {
    const ratio = Math.min(1, Math.max(0, fill.ratio))
    const radius = 46
    const circumference = TAU * radius
    return (
      <div className="visual visual-ring" aria-hidden="true">
        <svg viewBox="0 0 100 100" preserveAspectRatio="xMidYMid meet">
          <circle className="ring-track" cx="50" cy="50" r={radius} />
          <circle
            className="ring-value"
            cx="50"
            cy="50"
            r={radius}
            strokeDasharray={circumference}
            strokeDashoffset={circumference * (1 - ratio)}
          />
        </svg>
      </div>
    )
  }

  if (visual === 'water') {
    const ratio = Math.min(1, Math.max(0, fill.ratio))
    return (
      <div className="visual visual-water" aria-hidden="true">
        <div className="water-fill" style={{ height: `${(ratio * 100).toFixed(2)}%` }}>
          <span className="water-wave water-wave-a" />
          <span className="water-wave water-wave-b" />
        </div>
      </div>
    )
  }

  return <canvas ref={canvasRef} className="visual visual-canvas" aria-hidden="true" />
}
