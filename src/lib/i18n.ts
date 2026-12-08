import type { FormatId, Part, Unit } from './formats'
import type { ThemeId } from './themes'

export type Locale = 'en' | 'ar' | 'es' | 'de' | 'ja' | 'zh'

export const LOCALES: Locale[] = ['en', 'ar', 'es', 'de', 'ja', 'zh']

export const LOCALE_NAMES: Record<Locale, string> = {
  en: 'English',
  ar: 'العربية',
  es: 'Español',
  de: 'Deutsch',
  ja: '日本語',
  zh: '中文',
}

export const LOCALE_DIR: Record<Locale, 'ltr' | 'rtl'> = {
  en: 'ltr',
  ar: 'rtl',
  es: 'ltr',
  de: 'ltr',
  ja: 'ltr',
  zh: 'ltr',
}

export type Strings = {
  appTitle: string
  appSubtitle: string
  remainingUntil: string
  finished: string
  connecting: string
  live: string
  offline: string
  settings: string
  dateLabel: string
  viewLabel: string
  copyLabel: string
  languageLabel: string
  themeLabel: string
  visualLabel: string
  visualOff: string
  visualDots: string
  visualBars: string
  visualRing: string
  visualSparkle: string
  visualWater: string
  stepLabel: string
  stepSecond: string
  stepMinute: string
  stepHour: string
  stepDay: string
  filledLabel: string
  save: string
  resetDate: string
  close: string
  settingsNote: string
  copy: string
  copied: string
  copyFailed: string
  customBadge: string
  hint: string
  installSite: string
  downloadTitle: string
  downloadSub: string
  downloadBtn: string
  downloadNote: string
  units: Record<Unit, { one: string; many: string }>
  formats: Record<FormatId, string>
  themes: Record<ThemeId, string>
  /** Used to join a pair, e.g. " and " / " und " / " و". */
  join: string
  /** Used between the parts when there are three or more, e.g. ", ". */
  list: string
}

export const STRINGS: Record<Locale, Strings> = {
  en: {
    appTitle: 'Countdown',
    appSubtitle: 'Time left until the date',
    remainingUntil: 'remaining until',
    finished: "Time's up",
    connecting: 'Syncing…',
    live: 'Online · updated',
    offline: 'Offline · saved data',
    settings: 'Settings',
    dateLabel: 'Target date',
    viewLabel: 'Display',
    copyLabel: 'Copy format',
    languageLabel: 'Language',
    themeLabel: 'Theme',
    save: 'Save',
    resetDate: 'Use default date',
    close: 'Close',
    settingsNote: 'Saved on this device only.',
    copy: 'Copy',
    copied: 'Copied',
    copyFailed: 'Copy failed',
    customBadge: 'Custom date',
    hint: 'Updates automatically every minute',
    installSite: 'Install site',
    downloadTitle: 'Android app',
    downloadSub: 'Same counter + home screen widget',
    downloadBtn: 'Install',
    downloadNote:
      'Version 1.5.1 · ~6 MB — open the file and allow installs from unknown sources.',
    units: {
      year: { one: 'year', many: 'years' },
      month: { one: 'month', many: 'months' },
      week: { one: 'week', many: 'weeks' },
      day: { one: 'day', many: 'days' },
      hour: { one: 'hour', many: 'hours' },
      minute: { one: 'minute', many: 'minutes' },
      second: { one: 'second', many: 'seconds' },
    },
    formats: {
      years: 'Years only',
      months: 'Months only',
      weeks: 'Weeks only',
      days: 'Days only',
      hours: 'Hours only',
      minutes: 'Minutes only',
      seconds: 'Seconds only',
      yearsMonths: 'Years & months',
      monthsWeeks: 'Months & weeks',
      weeksDays: 'Weeks & days',
      daysHours: 'Days & hours',
      hoursMinutes: 'Hours & minutes',
      minutesSeconds: 'Minutes & seconds',
      yearsToSeconds: 'Years → seconds',
      monthsToSeconds: 'Months → seconds',
      weeksToSeconds: 'Weeks → seconds',
      daysToSeconds: 'Days → seconds',
      hoursToSeconds: 'Hours → seconds',
    },
    themes: {
      midnight: 'Midnight',
      aurora: 'Aurora',
      sunset: 'Sunset',
      nord: 'Nord',
      daylight: 'Daylight',
      sakura: 'Sakura',
    },
    visualLabel: 'Background',
    visualOff: 'Off',
    visualDots: 'Dots',
    visualBars: 'Bars',
    visualRing: 'Ring',
    visualSparkle: 'Sparkles',
    visualWater: 'Water',
    stepLabel: 'Add a point every',
    stepSecond: 'Second',
    stepMinute: 'Minute',
    stepHour: 'Hour',
    stepDay: 'Day',
    filledLabel: 'filled',
    join: ' and ',
    list: ', ',
  },

  ar: {
    appTitle: 'العد التنازلي',
    appSubtitle: 'الوقت المتبقي حتى الموعد',
    remainingUntil: 'متبقٍ حتى الموعد',
    finished: 'حان الموعد',
    connecting: 'جارٍ التحديث…',
    live: 'متصل · محدَّث',
    offline: 'أوفلاين · بيانات محفوظة',
    settings: 'الإعدادات',
    dateLabel: 'تاريخ الموعد',
    viewLabel: 'طريقة العرض',
    copyLabel: 'صيغة النسخ',
    languageLabel: 'اللغة',
    themeLabel: 'المظهر',
    save: 'حفظ',
    resetDate: 'استعادة الافتراضي',
    close: 'إغلاق',
    settingsNote: 'الإعدادات تُحفظ على هذا الجهاز فقط.',
    copy: 'نسخ',
    copied: 'تم النسخ',
    copyFailed: 'تعذّر النسخ',
    customBadge: 'موعد مخصص',
    hint: 'تُحدَّث البيانات تلقائياً كل دقيقة',
    installSite: 'تثبيت الموقع',
    downloadTitle: 'تطبيق الأندرويد',
    downloadSub: 'نفس العدّاد + ودجت على الشاشة الرئيسية',
    downloadBtn: 'تثبيت',
    downloadNote: 'الإصدار 1.5.1 · حوالي 6 ميجابايت — افتح الملف واسمح بالتثبيت من مصادر غير معروفة.',
    units: {
      year: { one: 'سنة', many: 'سنوات' },
      month: { one: 'شهر', many: 'أشهر' },
      week: { one: 'أسبوع', many: 'أسابيع' },
      day: { one: 'يوم', many: 'أيام' },
      hour: { one: 'ساعة', many: 'ساعات' },
      minute: { one: 'دقيقة', many: 'دقائق' },
      second: { one: 'ثانية', many: 'ثوانٍ' },
    },
    formats: {
      years: 'سنوات فقط',
      months: 'أشهر فقط',
      weeks: 'أسابيع فقط',
      days: 'أيام فقط',
      hours: 'ساعات فقط',
      minutes: 'دقائق فقط',
      seconds: 'ثوانٍ فقط',
      yearsMonths: 'سنوات وأشهر',
      monthsWeeks: 'أشهر وأسابيع',
      weeksDays: 'أسابيع وأيام',
      daysHours: 'أيام وساعات',
      hoursMinutes: 'ساعات ودقائق',
      minutesSeconds: 'دقائق وثوانٍ',
      yearsToSeconds: 'سنوات إلى ثوانٍ',
      monthsToSeconds: 'أشهر إلى ثوانٍ',
      weeksToSeconds: 'أسابيع إلى ثوانٍ',
      daysToSeconds: 'أيام إلى ثوانٍ',
      hoursToSeconds: 'ساعات إلى ثوانٍ',
    },
    themes: {
      midnight: 'منتصف الليل',
      aurora: 'الشفق القطبي',
      sunset: 'الغروب',
      nord: 'الشمال',
      daylight: 'النهار',
      sakura: 'ساكورا',
    },
    visualLabel: 'الخلفية',
    visualOff: 'إيقاف',
    visualDots: 'نقاط',
    visualBars: 'أعمدة',
    visualRing: 'حلقة',
    visualSparkle: 'نجوم',
    visualWater: 'ماء',
    stepLabel: 'أضف نقطة كل',
    stepSecond: 'ثانية',
    stepMinute: 'دقيقة',
    stepHour: 'ساعة',
    stepDay: 'يوم',
    filledLabel: 'مكتمل',
    join: ' و',
    list: ' و',
  },

  es: {
    appTitle: 'Cuenta regresiva',
    appSubtitle: 'Tiempo restante hasta la fecha',
    remainingUntil: 'hasta la fecha',
    finished: '¡Llegó el día!',
    connecting: 'Sincronizando…',
    live: 'En línea · actualizado',
    offline: 'Sin conexión · datos guardados',
    settings: 'Ajustes',
    dateLabel: 'Fecha objetivo',
    viewLabel: 'Formato de vista',
    copyLabel: 'Formato al copiar',
    languageLabel: 'Idioma',
    themeLabel: 'Tema',
    save: 'Guardar',
    resetDate: 'Usar fecha predeterminada',
    close: 'Cerrar',
    settingsNote: 'Se guarda solo en este dispositivo.',
    copy: 'Copiar',
    copied: 'Copiado',
    copyFailed: 'No se pudo copiar',
    customBadge: 'Fecha personalizada',
    hint: 'Se actualiza automáticamente cada minuto',
    installSite: 'Instalar sitio',
    downloadTitle: 'App para Android',
    downloadSub: 'El mismo contador + widget de inicio',
    downloadBtn: 'Instalar',
    downloadNote:
      'Versión 1.5.1 · ~6 MB — abre el archivo y permite instalar desde orígenes desconocidos.',
    units: {
      year: { one: 'año', many: 'años' },
      month: { one: 'mes', many: 'meses' },
      week: { one: 'semana', many: 'semanas' },
      day: { one: 'día', many: 'días' },
      hour: { one: 'hora', many: 'horas' },
      minute: { one: 'minuto', many: 'minutos' },
      second: { one: 'segundo', many: 'segundos' },
    },
    formats: {
      years: 'Solo años',
      months: 'Solo meses',
      weeks: 'Solo semanas',
      days: 'Solo días',
      hours: 'Solo horas',
      minutes: 'Solo minutos',
      seconds: 'Solo segundos',
      yearsMonths: 'Años y meses',
      monthsWeeks: 'Meses y semanas',
      weeksDays: 'Semanas y días',
      daysHours: 'Días y horas',
      hoursMinutes: 'Horas y minutos',
      minutesSeconds: 'Minutos y segundos',
      yearsToSeconds: 'Años → segundos',
      monthsToSeconds: 'Meses → segundos',
      weeksToSeconds: 'Semanas → segundos',
      daysToSeconds: 'Días → segundos',
      hoursToSeconds: 'Horas → segundos',
    },
    themes: {
      midnight: 'Medianoche',
      aurora: 'Aurora',
      sunset: 'Atardecer',
      nord: 'Norte',
      daylight: 'Luz de día',
      sakura: 'Sakura',
    },
    visualLabel: 'Fondo',
    visualOff: 'Desactivado',
    visualDots: 'Puntos',
    visualBars: 'Barras',
    visualRing: 'Anillo',
    visualSparkle: 'Destellos',
    visualWater: 'Agua',
    stepLabel: 'Un punto cada',
    stepSecond: 'Segundo',
    stepMinute: 'Minuto',
    stepHour: 'Hora',
    stepDay: 'Día',
    filledLabel: 'completado',
    join: ' y ',
    list: ', ',
  },

  de: {
    appTitle: 'Countdown',
    appSubtitle: 'Verbleibende Zeit bis zum Datum',
    remainingUntil: 'bis zum Datum',
    finished: 'Es ist so weit!',
    connecting: 'Synchronisiere…',
    live: 'Online · aktualisiert',
    offline: 'Offline · gespeicherte Daten',
    settings: 'Einstellungen',
    dateLabel: 'Zieldatum',
    viewLabel: 'Ansicht',
    copyLabel: 'Kopierformat',
    languageLabel: 'Sprache',
    themeLabel: 'Design',
    save: 'Speichern',
    resetDate: 'Standarddatum verwenden',
    close: 'Schließen',
    settingsNote: 'Wird nur auf diesem Gerät gespeichert.',
    copy: 'Kopieren',
    copied: 'Kopiert',
    copyFailed: 'Kopieren fehlgeschlagen',
    customBadge: 'Eigenes Datum',
    hint: 'Wird jede Minute automatisch aktualisiert',
    installSite: 'Seite installieren',
    downloadTitle: 'Android-App',
    downloadSub: 'Derselbe Countdown + Widget',
    downloadBtn: 'Installieren',
    downloadNote:
      'Version 1.5.1 · ~6 MB — Datei öffnen und Installation aus unbekannten Quellen erlauben.',
    units: {
      year: { one: 'Jahr', many: 'Jahre' },
      month: { one: 'Monat', many: 'Monate' },
      week: { one: 'Woche', many: 'Wochen' },
      day: { one: 'Tag', many: 'Tage' },
      hour: { one: 'Stunde', many: 'Stunden' },
      minute: { one: 'Minute', many: 'Minuten' },
      second: { one: 'Sekunde', many: 'Sekunden' },
    },
    formats: {
      years: 'Nur Jahre',
      months: 'Nur Monate',
      weeks: 'Nur Wochen',
      days: 'Nur Tage',
      hours: 'Nur Stunden',
      minutes: 'Nur Minuten',
      seconds: 'Nur Sekunden',
      yearsMonths: 'Jahre & Monate',
      monthsWeeks: 'Monate & Wochen',
      weeksDays: 'Wochen & Tage',
      daysHours: 'Tage & Stunden',
      hoursMinutes: 'Stunden & Minuten',
      minutesSeconds: 'Minuten & Sekunden',
      yearsToSeconds: 'Jahre → Sekunden',
      monthsToSeconds: 'Monate → Sekunden',
      weeksToSeconds: 'Wochen → Sekunden',
      daysToSeconds: 'Tage → Sekunden',
      hoursToSeconds: 'Stunden → Sekunden',
    },
    themes: {
      midnight: 'Mitternacht',
      aurora: 'Polarlicht',
      sunset: 'Sonnenuntergang',
      nord: 'Norden',
      daylight: 'Tageslicht',
      sakura: 'Sakura',
    },
    visualLabel: 'Hintergrund',
    visualOff: 'Aus',
    visualDots: 'Punkte',
    visualBars: 'Balken',
    visualRing: 'Ring',
    visualSparkle: 'Funken',
    visualWater: 'Wasser',
    stepLabel: 'Ein Punkt je',
    stepSecond: 'Sekunde',
    stepMinute: 'Minute',
    stepHour: 'Stunde',
    stepDay: 'Tag',
    filledLabel: 'gefüllt',
    join: ' und ',
    list: ', ',
  },

  ja: {
    appTitle: 'カウントダウン',
    appSubtitle: '指定日までの残り時間',
    remainingUntil: '指定日まで',
    finished: '当日になりました',
    connecting: '更新中…',
    live: 'オンライン · 更新済み',
    offline: 'オフライン · 保存データ',
    settings: '設定',
    dateLabel: '目標日',
    viewLabel: '表示形式',
    copyLabel: 'コピー形式',
    languageLabel: '言語',
    themeLabel: 'テーマ',
    save: '保存',
    resetDate: '既定の日付に戻す',
    close: '閉じる',
    settingsNote: 'この端末にのみ保存されます。',
    copy: 'コピー',
    copied: 'コピーしました',
    copyFailed: 'コピーできません',
    customBadge: 'カスタム日付',
    hint: '1分ごとに自動更新されます',
    installSite: 'サイトをインストール',
    downloadTitle: 'Android アプリ',
    downloadSub: '同じカウントダウン + ウィジェット',
    downloadBtn: 'インストール',
    downloadNote:
      'バージョン 1.5.1 · 約 6 MB — ファイルを開き、提供元不明のアプリのインストールを許可してください。',
    units: {
      year: { one: '年', many: '年' },
      month: { one: 'ヶ月', many: 'ヶ月' },
      week: { one: '週間', many: '週間' },
      day: { one: '日', many: '日' },
      hour: { one: '時間', many: '時間' },
      minute: { one: '分', many: '分' },
      second: { one: '秒', many: '秒' },
    },
    formats: {
      years: '年のみ',
      months: '月のみ',
      weeks: '週のみ',
      days: '日のみ',
      hours: '時間のみ',
      minutes: '分のみ',
      seconds: '秒のみ',
      yearsMonths: '年と月',
      monthsWeeks: '月と週',
      weeksDays: '週と日',
      daysHours: '日と時間',
      hoursMinutes: '時間と分',
      minutesSeconds: '分と秒',
      yearsToSeconds: '年 → 秒',
      monthsToSeconds: '月 → 秒',
      weeksToSeconds: '週 → 秒',
      daysToSeconds: '日 → 秒',
      hoursToSeconds: '時間 → 秒',
    },
    themes: {
      midnight: 'ミッドナイト',
      aurora: 'オーロラ',
      sunset: 'サンセット',
      nord: 'ノール',
      daylight: 'デイライト',
      sakura: 'サクラ',
    },
    visualLabel: '背景',
    visualOff: 'オフ',
    visualDots: 'ドット',
    visualBars: 'バー',
    visualRing: 'リング',
    visualSparkle: 'きらめき',
    visualWater: '水',
    stepLabel: 'ポイントの間隔',
    stepSecond: '秒',
    stepMinute: '分',
    stepHour: '時間',
    stepDay: '日',
    filledLabel: '達成',
    join: '',
    list: '',
  },

  zh: {
    appTitle: '倒计时',
    appSubtitle: '距离目标日期的时间',
    remainingUntil: '距离目标日期',
    finished: '时间到了',
    connecting: '同步中…',
    live: '在线 · 已更新',
    offline: '离线 · 已保存数据',
    settings: '设置',
    dateLabel: '目标日期',
    viewLabel: '显示格式',
    copyLabel: '复制格式',
    languageLabel: '语言',
    themeLabel: '主题',
    save: '保存',
    resetDate: '恢复默认日期',
    close: '关闭',
    settingsNote: '仅保存在此设备上。',
    copy: '复制',
    copied: '已复制',
    copyFailed: '复制失败',
    customBadge: '自定义日期',
    hint: '每分钟自动更新',
    installSite: '安装网站',
    downloadTitle: '安卓应用',
    downloadSub: '同样的倒计时 + 桌面小组件',
    downloadBtn: '安装',
    downloadNote: '版本 1.5.1 · 约 6 MB — 下载后打开文件并允许安装未知来源的应用。',
    units: {
      year: { one: '年', many: '年' },
      month: { one: '个月', many: '个月' },
      week: { one: '周', many: '周' },
      day: { one: '天', many: '天' },
      hour: { one: '小时', many: '小时' },
      minute: { one: '分钟', many: '分钟' },
      second: { one: '秒', many: '秒' },
    },
    formats: {
      years: '仅年',
      months: '仅月',
      weeks: '仅周',
      days: '仅天',
      hours: '仅小时',
      minutes: '仅分钟',
      seconds: '仅秒',
      yearsMonths: '年和月',
      monthsWeeks: '月和周',
      weeksDays: '周和天',
      daysHours: '天和小时',
      hoursMinutes: '小时和分钟',
      minutesSeconds: '分钟和秒',
      yearsToSeconds: '年 → 秒',
      monthsToSeconds: '月 → 秒',
      weeksToSeconds: '周 → 秒',
      daysToSeconds: '天 → 秒',
      hoursToSeconds: '小时 → 秒',
    },
    themes: {
      midnight: '午夜',
      aurora: '极光',
      sunset: '日落',
      nord: '北欧',
      daylight: '日光',
      sakura: '樱花',
    },
    visualLabel: '背景效果',
    visualOff: '关闭',
    visualDots: '圆点',
    visualBars: '条形',
    visualRing: '圆环',
    visualSparkle: '星光',
    visualWater: '水波',
    stepLabel: '每个点代表',
    stepSecond: '秒',
    stepMinute: '分钟',
    stepHour: '小时',
    stepDay: '天',
    filledLabel: '已完成',
    join: '',
    list: '',
  },
}

const DATE_LOCALE: Record<Locale, string> = {
  en: 'en-GB',
  ar: 'ar-EG-u-nu-latn',
  es: 'es-ES',
  de: 'de-DE',
  ja: 'ja-JP',
  zh: 'zh-CN',
}

export function formatDate(millis: number, locale: Locale): string {
  return new Intl.DateTimeFormat(DATE_LOCALE[locale], {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    year: 'numeric',
  }).format(new Date(millis))
}

/** Digits stay Western ("123") in every language, including Arabic. */
export function formatNumber(value: number, locale: Locale): string {
  return new Intl.NumberFormat(locale === 'ar' ? 'ar-EG-u-nu-latn' : locale).format(value)
}

/** Arabic uses the plural only for 3–10, every other language for anything but 1. */
export function unitLabel(locale: Locale, unit: Unit, value: number): string {
  const forms = STRINGS[locale].units[unit]
  if (locale === 'ar') return value >= 3 && value <= 10 ? forms.many : forms.one
  if (locale === 'ja' || locale === 'zh') return forms.one
  return value === 1 ? forms.one : forms.many
}

/** "1 year and 3 months" / "1 year, 3 months and 2 weeks". */
export function describeParts(parts: Part[], locale: Locale): string {
  const strings = STRINGS[locale]
  const compact = locale === 'ja' || locale === 'zh'
  const space = compact ? '' : ' '
  const render = (part: Part) =>
    `${formatNumber(part.value, locale)}${space}${unitLabel(locale, part.unit, part.value)}`

  if (parts.length <= 1) return parts.map(render).join('')

  const last = render(parts[parts.length - 1])
  const head = parts.slice(0, -1).map(render).join(strings.list)
  return head + strings.join + last
}
