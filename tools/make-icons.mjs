// Generates the PWA icons with a tiny dependency-free PNG encoder.
// Usage: node tools/make-icons.mjs
import { deflateSync } from 'node:zlib'
import { mkdirSync, writeFileSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const here = dirname(fileURLToPath(import.meta.url))
const outDir = join(here, '..', 'public', 'icons')

const crcTable = (() => {
  const table = new Int32Array(256)
  for (let n = 0; n < 256; n += 1) {
    let c = n
    for (let k = 0; k < 8; k += 1) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1
    table[n] = c
  }
  return table
})()

function crc32(buffer) {
  let c = 0xffffffff
  for (const byte of buffer) c = crcTable[(c ^ byte) & 0xff] ^ (c >>> 8)
  return (c ^ 0xffffffff) >>> 0
}

function chunk(type, data) {
  const length = Buffer.alloc(4)
  length.writeUInt32BE(data.length, 0)
  const typeAndData = Buffer.concat([Buffer.from(type, 'ascii'), data])
  const crc = Buffer.alloc(4)
  crc.writeUInt32BE(crc32(typeAndData), 0)
  return Buffer.concat([length, typeAndData, crc])
}

function encodePng(width, height, pixels) {
  const raw = Buffer.alloc((width * 4 + 1) * height)
  for (let y = 0; y < height; y += 1) {
    const rowStart = y * (width * 4 + 1)
    raw[rowStart] = 0
    pixels.copy(raw, rowStart + 1, y * width * 4, (y + 1) * width * 4)
  }
  const ihdr = Buffer.alloc(13)
  ihdr.writeUInt32BE(width, 0)
  ihdr.writeUInt32BE(height, 4)
  ihdr[8] = 8
  ihdr[9] = 6
  return Buffer.concat([
    Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]),
    chunk('IHDR', ihdr),
    chunk('IDAT', deflateSync(raw, { level: 9 })),
    chunk('IEND', Buffer.alloc(0)),
  ])
}

const clamp = (v, min, max) => (v < min ? min : v > max ? max : v)
const mix = (a, b, t) => a + (b - a) * t
const smooth = (edge0, edge1, x) => {
  const t = clamp((x - edge0) / (edge1 - edge0), 0, 1)
  return t * t * (3 - 2 * t)
}

/** Distance from point to a line segment. */
function segmentDistance(px, py, ax, ay, bx, by) {
  const dx = bx - ax
  const dy = by - ay
  const lengthSq = dx * dx + dy * dy
  const t = lengthSq === 0 ? 0 : clamp(((px - ax) * dx + (py - ay) * dy) / lengthSq, 0, 1)
  const cx = ax + dx * t
  const cy = ay + dy * t
  return Math.hypot(px - cx, py - cy)
}

function drawIcon(size, { scale = 1, rounded = true } = {}) {
  const pixels = Buffer.alloc(size * size * 4)
  const center = size / 2
  const radius = size * 0.3 * scale
  const thickness = size * 0.072 * scale
  const handThickness = size * 0.058 * scale
  const sizeF = size

  for (let y = 0; y < size; y += 1) {
    for (let x = 0; x < size; x += 1) {
      const px = x + 0.5
      const py = y + 0.5

      // Background gradient + corner falloff (adaptive icons are masked anyway).
      const vertical = py / sizeF
      let r = mix(10, 26, vertical)
      let g = mix(15, 14, vertical)
      let b = mix(46, 60, vertical)

      const glow = Math.max(0, 1 - Math.hypot(px - sizeF * 0.28, py - sizeF * 0.22) / (sizeF * 0.75))
      r += glow * 22
      g += glow * 38
      b += glow * 70

      let alpha = 255

      // Clock ring.
      const dist = Math.hypot(px - center, py - center)
      const ring = smooth(thickness * 0.5 + 1.2, thickness * 0.5 - 1.2, Math.abs(dist - radius))
      if (ring > 0) {
        const t = clamp((px + py) / (2 * sizeF), 0, 1)
        r = mix(r, mix(190, 255, t), ring)
        g = mix(g, mix(235, 255, t), ring)
        b = mix(b, 255, ring)
      }

      // Clock hands: a long minute hand up, a short hour hand to the right.
      const minute = segmentDistance(
        px,
        py,
        center,
        center,
        center,
        center - radius * 0.62,
      )
      const hour = segmentDistance(
        px,
        py,
        center,
        center,
        center + radius * 0.44,
        center + radius * 0.3,
      )
      const hand =
        Math.max(
          smooth(handThickness * 0.5 + 1.1, handThickness * 0.5 - 1.1, minute),
          smooth(handThickness * 0.5 + 1.1, handThickness * 0.5 - 1.1, hour),
        ) * smooth(radius + thickness, radius, dist)
      if (hand > 0) {
        r = mix(r, 255, hand)
        g = mix(g, 255, hand)
        b = mix(b, 255, hand)
      }

      // Center dot.
      const dot = smooth(size * 0.026, size * 0.012, dist)
      if (dot > 0) {
        r = mix(r, 125, dot)
        g = mix(g, 211, dot)
        b = mix(b, 252, dot)
      }

      const index = (y * size + x) * 4
      pixels[index] = clamp(Math.round(r), 0, 255)
      pixels[index + 1] = clamp(Math.round(g), 0, 255)
      pixels[index + 2] = clamp(Math.round(b), 0, 255)
      pixels[index + 3] = rounded ? alpha : alpha
    }
  }

  return encodePng(size, size, pixels)
}

mkdirSync(outDir, { recursive: true })

const targets = [
  { file: 'icon-192.png', size: 192, scale: 1 },
  { file: 'icon-512.png', size: 512, scale: 1 },
  { file: 'icon-maskable-512.png', size: 512, scale: 0.78 },
  { file: 'apple-touch-icon.png', size: 180, scale: 1 },
]

for (const target of targets) {
  const png = drawIcon(target.size, { scale: target.scale })
  writeFileSync(join(outDir, target.file), png)
  console.log(`wrote ${target.file} (${target.size}x${target.size})`)
}

// 1024px master artwork used for the Android launcher / Play Store.
const master = drawIcon(1024, { scale: 1 })
writeFileSync(join(outDir, 'icon-1024.png'), master)
console.log('wrote icon-1024.png')

// Legacy launcher icons (pre-adaptive fallback) for the Android project.
const androidRes = join(here, '..', 'android', 'app', 'src', 'main', 'res')
const densities = [
  ['mdpi', 48],
  ['hdpi', 72],
  ['xhdpi', 96],
  ['xxhdpi', 144],
  ['xxxhdpi', 192],
]

for (const [density, size] of densities) {
  const dir = join(androidRes, `mipmap-${density}`)
  mkdirSync(dir, { recursive: true })
  const png = drawIcon(size, { scale: 1 })
  writeFileSync(join(dir, 'ic_launcher.png'), png)
  writeFileSync(join(dir, 'ic_launcher_round.png'), png)
  console.log(`wrote android mipmap-${density}/ic_launcher.png (${size}px)`)
}

