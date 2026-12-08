// Sets the countdown target date, then (optionally) publishes the site.
//
//   node tools/set-target.mjs "2027-01-01"
//   node tools/set-target.mjs "2027-01-01 09:30" --title "..." --subtitle "..." --start "2026-10-01" --deploy
//
// Dates without a time are read as local midnight of the machine running the
// script. `npm run set-date -- "2027-01-01"` is a shorter way to call it.
import { execFileSync } from 'node:child_process'
import { readFileSync, writeFileSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const here = dirname(fileURLToPath(import.meta.url))
const configPath = join(here, '..', 'public', 'config.json')

function parseArgs(argv) {
  const positional = []
  const flags = {}
  for (let i = 0; i < argv.length; i += 1) {
    const arg = argv[i]
    if (arg.startsWith('--')) {
      if (argv[i + 1] && !argv[i + 1].startsWith('--')) {
        flags[arg.slice(2)] = argv[i + 1]
        i += 1
      } else {
        flags[arg.slice(2)] = true
      }
    } else {
      positional.push(arg)
    }
  }
  return { positional, flags }
}

/** "2027-01-01" | "2027-01-01 09:30" | full ISO string -> Date */
function parseDate(input) {
  if (!input) return null
  const trimmed = String(input).trim()
  if (/^\d{4}-\d{2}-\d{2}$/.test(trimmed)) {
    const [year, month, day] = trimmed.split('-').map(Number)
    return new Date(year, month - 1, day, 0, 0, 0, 0)
  }
  if (/^\d{4}-\d{2}-\d{2}[ T]\d{2}:\d{2}$/.test(trimmed)) {
    return new Date(`${trimmed.replace(' ', 'T')}:00`)
  }
  const parsed = new Date(trimmed)
  return Number.isNaN(parsed.getTime()) ? null : parsed
}

function isoLocal(date) {
  const offset = -date.getTimezoneOffset()
  const sign = offset >= 0 ? '+' : '-'
  const pad = (value) => String(Math.floor(Math.abs(value))).padStart(2, '0')
  const local = new Date(date.getTime() - date.getTimezoneOffset() * 60_000)
    .toISOString()
    .slice(0, 19)
  return `${local}${sign}${pad(offset / 60)}:${pad(offset % 60)}`
}

const { positional, flags } = parseArgs(process.argv.slice(2))
const target = parseDate(positional[0])
if (!target) {
  console.error(
    'Usage: node tools/set-target.mjs "2027-01-01" [--title ...] [--subtitle ...] [--start ...] [--deploy]',
  )
  process.exit(1)
}

const current = JSON.parse(readFileSync(configPath, 'utf8'))
const start = parseDate(flags.start)

const next = {
  title: typeof flags.title === 'string' ? flags.title : current.title,
  subtitle: typeof flags.subtitle === 'string' ? flags.subtitle : current.subtitle,
  targetDate: isoLocal(target),
  startDate: start ? isoLocal(start) : current.startDate,
  updatedAt: isoLocal(new Date()),
}

// Drop the optional start date instead of writing null when it is not set.
if (!next.startDate) delete next.startDate

writeFileSync(configPath, `${JSON.stringify(next, null, 2)}\n`, 'utf8')
console.log(`config.json → ${next.targetDate}`)

if (flags.deploy) {
  console.log('publishing to Firebase Hosting…')
  execFileSync('npm', ['run', 'deploy'], { stdio: 'inherit', shell: true })
}
