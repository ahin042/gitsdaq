import type { WeeklyCandle } from '../api/types.ts'
import { monthMarks } from './months.ts'
import './MonthAxis.css'

export function MonthAxis({ candles }: { candles: WeeklyCandle[] }) {
  return (
    <div className="month-axis" aria-hidden="true">
      {monthMarks(candles).map(({ index, month }) => (
        <span key={index} style={{ left: `${((index + 0.5) / candles.length) * 100}%` }}>
          {month}월
        </span>
      ))}
    </div>
  )
}
