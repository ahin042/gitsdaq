import { expect, it } from 'vitest'
import type { WeeklyCandle } from '../api/types.ts'
import { weeklyPoints } from './movingAverage.ts'

it('각 주의 마지막 날 값만 쓰고, 값이 없는 주는 건너뛴다', () => {
  const week = (from: string, to: string): WeeklyCandle => ({
    from,
    to,
    open: 1,
    high: 1,
    low: 1,
    close: 1,
    volume: 0,
  })
  const candles = [week('2026-04-01', '2026-04-04'), week('2026-04-05', '2026-04-11')]
  const average = {
    days: 5,
    points: [
      { date: '2026-04-05', value: 10 },
      { date: '2026-04-11', value: 20 },
    ],
  }

  expect(weeklyPoints(average, candles)).toEqual([{ index: 1, value: 20 }])
})
