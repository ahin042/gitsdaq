import type { CSSProperties } from 'react'
import './AverageLegend.css'

export function AverageLegend({ days }: { days: number[] }) {
  return (
    <ul className="average-legend" aria-label="이동평균선">
      {days.map((day) => (
        <li key={day} style={{ '--legend-color': `var(--color-average-${day})` } as CSSProperties}>
          {day}일
        </li>
      ))}
    </ul>
  )
}
