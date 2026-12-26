import type { MovingAverage, WeeklyCandle } from '../api/types.ts'

interface WeeklyPoint {
  index: number
  value: number
}

// 날마다 계산한 이동평균에서 각 주의 마지막 날 값만 골라 캔들 위치에 맞춘다
export function weeklyPoints(average: MovingAverage, candles: WeeklyCandle[]): WeeklyPoint[] {
  const values = new Map(average.points.map((point) => [point.date, point.value]))
  return candles.flatMap((candle, index) => {
    const value = values.get(candle.to)
    return value === undefined ? [] : [{ index, value }]
  })
}
