import type { WeeklyCandle } from '../api/types.ts'
import { BODY_RATIO, bodyWidth, MAX_BODY_WIDTH, type ScaleY } from './scale.ts'

const LABEL_HEIGHT = 22
const BESIDE_GAP = 7
const CLEARANCE = 4

interface LabelPosition {
  x: number
  y: number
}

interface LabelOptions {
  candles: WeeklyCandle[]
  index: number
  kind: 'highest' | 'lowest'
  labelWidth: number
  chartWidth: number
  scaleY: ScaleY
}

// 최고·최저 글자를 캔들과 겹치지 않는 가장 가까운 자리에 놓는다. 왼쪽 위 모서리의 좌표를 돌려준다
export function placePriceLabel(options: LabelOptions): LabelPosition {
  const { candles, index, kind, labelWidth, chartWidth, scaleY } = options
  const slot = chartWidth / candles.length
  const halfBody = (slot * bodyWidth(candles.length, chartWidth, BODY_RATIO, MAX_BODY_WIDTH)) / 2
  const gap = halfBody + BESIDE_GAP
  const center = slot * (index + 0.5)
  const level = scaleY(kind === 'highest' ? candles[index].high : candles[index].low)
  const beside = level - LABEL_HEIGHT / 2
  const centered = Math.max(0, Math.min(chartWidth - labelWidth, center - labelWidth / 2))

  const candidates = [
    { x: center - gap - labelWidth, y: beside },
    { x: center + gap, y: beside },
  ]
  for (let y = level - LABEL_HEIGHT * 2; y > 0; y -= 8) {
    candidates.push({ x: centered, y })
  }

  const isFree = ({ x, y }: LabelPosition) =>
    x >= 0 &&
    x + labelWidth <= chartWidth &&
    candles.every((candle, candleIndex) => {
      const candleX = slot * (candleIndex + 0.5)
      const apart = candleX < x - halfBody || candleX > x + labelWidth + halfBody
      return (
        apart ||
        scaleY(candle.high) > y + LABEL_HEIGHT + CLEARANCE ||
        scaleY(candle.low) < y - CLEARANCE
      )
    })

  // 빈 자리가 없으면 캔들이 닿지 않는 차트 바로 위에 둔다
  return candidates.find(isFree) ?? { x: centered, y: -LABEL_HEIGHT - CLEARANCE }
}
