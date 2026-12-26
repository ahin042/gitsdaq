import { describe, expect, it } from 'vitest'
import type { WeeklyCandle } from '../api/types.ts'
import { monthMarks } from './months.ts'
import { placePriceLabel } from './priceLabel.ts'
import { bodyWidth, candleScale, priceScale } from './scale.ts'

function candle(low: number, high: number, from = '2026-04-01'): WeeklyCandle {
  return { from, to: from, open: low, close: high, low, high, volume: 1 }
}

describe('scale', () => {
  it('가장 비싼 값은 맨 위, 가장 싼 값은 맨 아래에 온다', () => {
    const scaleY = candleScale([candle(100, 200), candle(150, 300)], 320)

    expect(scaleY(300)).toBe(0)
    expect(scaleY(100)).toBe(320)
  })

  it('값이 모두 같으면 가운데에 그린다', () => {
    expect(priceScale(10_000, 10_000, 320)(10_000)).toBe(160)
  })

  it('캔들이 적으면 몸통 폭을 제한한다', () => {
    expect(bodyWidth(39, 1152, 0.61, 48)).toBe(0.61)
    expect(bodyWidth(2, 1152, 0.61, 48) * (1152 / 2)).toBeCloseTo(48)
  })
})

describe('monthMarks', () => {
  it('달이 바뀌는 주에만 표시한다', () => {
    const candles = ['2026-04-01', '2026-04-05', '2026-04-26', '2026-05-03'].map((from) => candle(1, 2, from))

    expect(monthMarks(candles)).toEqual([
      { index: 0, month: 4 },
      { index: 3, month: 5 },
    ])
  })

  it('첫 주 바로 다음에 달이 바뀌면 첫 주는 뺀다', () => {
    const candles = ['2025-12-27', '2026-01-03', '2026-01-10'].map((from) => candle(1, 2, from))

    expect(monthMarks(candles)).toEqual([{ index: 1, month: 1 }])
  })
})

describe('placePriceLabel', () => {
  const place = (candles: WeeklyCandle[], index: number, kind: 'highest' | 'lowest') =>
    placePriceLabel({
      candles,
      index,
      kind,
      labelWidth: 200,
      chartWidth: 1000,
      scaleY: candleScale(candles, 320),
    })

  it('왼쪽이 비어 있으면 캔들 왼쪽에 둔다', () => {
    const candles = [...Array<WeeklyCandle>(9).fill(candle(100, 150)), candle(100, 300)]

    expect(place(candles, 9, 'highest')).toEqual({ x: 950 - 31 - 200, y: -11 })
  })

  it('왼쪽 끝을 넘으면 오른쪽에 둔다', () => {
    const candles = [candle(100, 300), ...Array<WeeklyCandle>(9).fill(candle(100, 150))]

    expect(place(candles, 0, 'highest')).toEqual({ x: 50 + 31, y: -11 })
  })

  it('양옆이 막히면 캔들 위쪽 빈 자리로 올린다', () => {
    const candles = Array<WeeklyCandle>(10).fill(candle(100, 110))
    candles[5] = candle(99, 110)
    candles[9] = candle(100, 300)
    const { y } = place(candles, 5, 'lowest')

    expect(y + 22).toBeLessThan(candleScale(candles, 320)(110))
  })

  it('빈 자리가 없으면 차트 위로 뺀다', () => {
    const candles = Array<WeeklyCandle>(10).fill(candle(100, 300))

    expect(place(candles, 5, 'highest').y).toBeLessThan(-22)
  })
})
