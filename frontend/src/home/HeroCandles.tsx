import type { CSSProperties } from 'react'
import '../chart/chartMotion.css'
import { indexStyle } from '../motion/indexStyle.ts'

// 첫 화면 배경 장식으로, 실제 데이터가 아니라 디자인에 그려진 모양이다
const CANDLES = [
  { high: 532, low: 601, top: 532, bottom: 601, rising: false },
  { high: 593, low: 610, top: 600, bottom: 602, rising: true },
  { high: 533, low: 600, top: 533, bottom: 600, rising: true },
  { high: 485, low: 541, top: 485, bottom: 533, rising: true },
  { high: 450, low: 488, top: 450, bottom: 485, rising: true },
  { high: 363, low: 450, top: 365, bottom: 450, rising: true },
  { high: 241, low: 365, top: 256, bottom: 365, rising: true },
  { high: 184, low: 256, top: 201, bottom: 256, rising: true },
  { high: 162, low: 201, top: 167, bottom: 201, rising: true },
  { high: 93, low: 167, top: 93, bottom: 167, rising: true },
  { high: 36, low: 93, top: 38, bottom: 93, rising: true },
  { high: 0, low: 42, top: 29, bottom: 38, rising: true },
  { high: 4, low: 49, top: 26, bottom: 29, rising: true },
  { high: 8, low: 51, top: 20, bottom: 26, rising: true },
  { high: 14, low: 90, top: 20, bottom: 90, rising: false },
  { high: 90, low: 122, top: 90, bottom: 122, rising: false },
  { high: 122, low: 188, top: 122, bottom: 188, rising: false },
  { high: 187, low: 211, top: 188, bottom: 204, rising: false },
  { high: 201, low: 239, top: 204, bottom: 228, rising: false },
]

const WIDTH = 700
const HEIGHT = 610
const BODY_WIDTH = 22
const STEP = WIDTH / CANDLES.length

export function HeroCandles({ className }: { className?: string }) {
  return (
    <svg
      className={className}
      style={{ '--count': CANDLES.length } as CSSProperties}
      viewBox={`0 0 ${WIDTH} ${HEIGHT}`}
      aria-hidden="true"
    >
      {CANDLES.map((candle, index) => {
        const x = STEP * (index + 0.5)
        const color = candle.rising ? 'var(--color-up)' : 'var(--color-down)'
        return (
          <g key={x} style={indexStyle(index)}>
            <line className="wick" x1={x} x2={x} y1={candle.high} y2={candle.low} stroke={color} strokeWidth={2} />
            <rect
              className={candle.rising ? 'bar' : 'bar bar-falling'}
              x={x - BODY_WIDTH / 2}
              y={candle.top}
              width={BODY_WIDTH}
              height={candle.bottom - candle.top}
              fill={color}
            />
          </g>
        )
      })}
    </svg>
  )
}
