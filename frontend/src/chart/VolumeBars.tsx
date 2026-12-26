import type { CSSProperties } from 'react'
import type { WeeklyCandle } from '../api/types.ts'
import { indexStyle } from '../motion/indexStyle.ts'
import { BODY_RATIO, bodyWidth, isRising, MAX_BODY_WIDTH } from './scale.ts'
import './chartMotion.css'

interface VolumeBarsProps {
  className?: string
  candles: WeeklyCandle[]
  height: number
  label: string
}

const CHART_WIDTH = 1152

// 기여가 없던 주도 자리가 보이도록 1px은 남긴다
export function VolumeBars({ className, candles, height, label }: VolumeBarsProps) {
  const width = bodyWidth(candles.length, CHART_WIDTH, BODY_RATIO, MAX_BODY_WIDTH)
  const highest = Math.max(1, ...candles.map((candle) => candle.volume))
  return (
    <svg
      className={className}
      style={{ '--count': candles.length } as CSSProperties}
      viewBox={`0 0 ${candles.length} ${height}`}
      preserveAspectRatio="none"
      role="img"
      aria-label={label}
    >
      {candles.map((candle, index) => {
        const barHeight = Math.max(1, (candle.volume / highest) * height)
        return (
          <rect
            key={candle.from}
            className="bar"
            style={indexStyle(index)}
            x={index + 0.5 - width / 2}
            y={height - barHeight}
            width={width}
            height={barHeight}
            fill={isRising(candle) ? 'var(--color-up)' : 'var(--color-down)'}
          />
        )
      })}
    </svg>
  )
}
