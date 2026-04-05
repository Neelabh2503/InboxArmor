"use client"
function getScoreColor(score: number) {
  const clamped = Math.max(0, Math.min(score, 100))
  if (clamped <= 50) {
    const ratio = clamped / 50
    const r = Math.round(34 + ratio * (245 - 34))
    const g = Math.round(197 + ratio * (158 - 197))
    const b = Math.round(94 + ratio * (11 - 94))
    return `rgb(${r},${g},${b})`
  } else {
    const ratio = (clamped - 50) / 50
    const r = Math.round(245 + ratio * (239 - 245))
    const g = Math.round(158 + ratio * (68 - 158))
    const b = Math.round(11 + ratio * (68 - 11))
    return `rgb(${r},${g},${b})`
  }
}

export function ConfidenceBar({ score }: { score: number }) {
  const color = getScoreColor(score)
  return (
    <div className="flex items-center gap-1.5">
      <div className="h-1 w-10 overflow-hidden rounded-full bg-muted">
        <div
          className="h-full rounded-full transition-all duration-700 ease-out"
          style={{ width: `${score}%`, backgroundColor: color }}
        />
      </div>
      <span className="font-mono text-[10px] font-bold" style={{ color }}>
        {score}%
      </span>
    </div>
  )
}

export function ConfidenceBadge({ score }: { score: number }) {
  
  const color = getScoreColor(score)

  return (
    <div
      className="flex h-10 w-10 items-center justify-center rounded-xl border-2 font-mono text-xs font-bold"
      style={{
        borderColor: color,
        color,
        backgroundColor: `${color}10`,
      }}
    >
      {score.toFixed(1)}
    </div>
  )
}
