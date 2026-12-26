import type { CSSProperties } from 'react'
import type { MoveSection } from '../api/types.ts'
import { indexStyle } from '../motion/indexStyle.ts'
import { bodyWidth, candleScale, isRising } from './scale.ts'
import './chartMotion.css'

interface SectionCandlesProps {
  className?: string
  section: MoveSection
}

const WIDTH = 560
const HEIGHT = 480
const LINE_WIDTH = 3

// 배경색 위에 한 가지 색으로 그린다. 구간의 방향과 같은 캔들은 채우고 반대인 캔들은 비운다
export function SectionCandles({ className, section }: SectionCandlesProps) {
  const { candles, changeRate } = section
  const scaleY = candleScale(candles, HEIGHT)
  const slot = WIDTH / candles.length
  const width = slot * bodyWidth(candles.length, WIDTH, 48 / 112, 48)

  return (
    <svg
      className={className}
      style={{ '--count': candles.length } as CSSProperties}
      viewBox={`0 0 ${WIDTH} ${HEIGHT}`}
      aria-hidden="true"
    >
      {candles.map((candle, index) => {
        const center = slot * (index + 0.5)
        const top = scaleY(Math.max(candle.open, candle.close))
        const bottom = scaleY(Math.min(candle.open, candle.close))
        const rising = isRising(candle)
        const filled = rising === changeRate >= 0
        return (
          <g key={candle.from} style={indexStyle(index)} stroke="currentcolor" strokeWidth={LINE_WIDTH}>
            <line className="wick" x1={center} x2={center} y1={scaleY(candle.high)} y2={scaleY(candle.low)} />
            <rect
              className={rising ? 'bar' : 'bar bar-falling'}
              x={center - width / 2}
              y={top}
              width={width}
              height={Math.max(LINE_WIDTH, bottom - top)}
              fill={filled ? 'currentcolor' : 'var(--theme-bg)'}
              strokeWidth={filled ? 0 : LINE_WIDTH}
            />
          </g>
        )
      })}
    </svg>
  )
}
