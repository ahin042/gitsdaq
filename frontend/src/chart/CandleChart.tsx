import type { CSSProperties, ReactNode } from 'react'
import type { WeeklyCandle } from '../api/types.ts'
import { indexStyle } from '../motion/indexStyle.ts'
import { BODY_RATIO, bodyWidth, isRising, MAX_BODY_WIDTH, type ScaleY } from './scale.ts'
import './chartMotion.css'

interface CandleChartProps {
  className?: string
  candles: WeeklyCandle[]
  scaleY: ScaleY
  height: number
  label: string
  // 캔들보다 뒤에 그릴 선
  children?: ReactNode
}

const CHART_WIDTH = 1152
const GRID_LINES = 5
const MIN_BODY_HEIGHT = 2

// 가로는 캔들 한 칸이 1, 세로는 픽셀이다. 가로로만 늘어난다
export function CandleChart({ className, candles, scaleY, height, label, children }: CandleChartProps) {
  const width = bodyWidth(candles.length, CHART_WIDTH, BODY_RATIO, MAX_BODY_WIDTH)
  return (
    <svg
      className={className}
      style={{ '--count': candles.length } as CSSProperties}
      viewBox={`0 0 ${candles.length} ${height}`}
      preserveAspectRatio="none"
      role="img"
      aria-label={label}
    >
      {Array.from({ length: GRID_LINES }, (_, index) => {
        const y = (height / (GRID_LINES - 1)) * index
        return (
          <line
            key={y}
            className="grid-line"
            x2={candles.length}
            y1={y}
            y2={y}
            stroke="var(--color-grid)"
            vectorEffect="non-scaling-stroke"
          />
        )
      })}
      {children}
      {candles.map((candle, index) => {
        const rising = isRising(candle)
        const color = rising ? 'var(--color-up)' : 'var(--color-down)'
        const top = scaleY(Math.max(candle.open, candle.close))
        const bottom = scaleY(Math.min(candle.open, candle.close))
        return (
          <g key={candle.from} style={indexStyle(index)} fill={color} stroke={color}>
            <line
              className="wick"
              x1={index + 0.5}
              x2={index + 0.5}
              y1={scaleY(candle.high)}
              y2={scaleY(candle.low)}
              strokeWidth={2}
              vectorEffect="non-scaling-stroke"
            />
            <rect
              className={rising ? 'bar' : 'bar bar-falling'}
              x={index + 0.5 - width / 2}
              y={top}
              width={width}
              height={Math.max(MIN_BODY_HEIGHT, bottom - top)}
              stroke="none"
            />
          </g>
        )
      })}
    </svg>
  )
}
