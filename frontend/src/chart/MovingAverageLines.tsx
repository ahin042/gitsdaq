import type { MovingAverage, WeeklyCandle } from '../api/types.ts'
import { weeklyPoints } from './movingAverage.ts'
import type { ScaleY } from './scale.ts'

interface MovingAverageLinesProps {
  averages: MovingAverage[]
  candles: WeeklyCandle[]
  scaleY: ScaleY
}

export function MovingAverageLines({ averages, candles, scaleY }: MovingAverageLinesProps) {
  return averages.map((average) => (
    <polyline
      key={average.days}
      points={weeklyPoints(average, candles)
        .map(({ index, value }) => `${index + 0.5},${scaleY(value).toFixed(2)}`)
        .join(' ')}
      fill="none"
      stroke={`var(--color-average-${average.days})`}
      strokeWidth={1.5}
      vectorEffect="non-scaling-stroke"
    />
  ))
}
