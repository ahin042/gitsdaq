import type { WeeklyCandle } from '../api/types.ts'

export type ScaleY = (price: number) => number

// 주봉과 거래량 막대의 폭. 한 칸에 대한 비율과 최대 픽셀이다
export const BODY_RATIO = 0.61
export const MAX_BODY_WIDTH = 48

// 가장 비싼 값이 맨 위(0), 가장 싼 값이 맨 아래(height)에 온다
export function priceScale(lowest: number, highest: number, height: number): ScaleY {
  const span = highest - lowest
  if (span === 0) {
    return () => height / 2
  }
  return (price) => ((highest - price) / span) * height
}

export function candleScale(candles: WeeklyCandle[], height: number): ScaleY {
  const lowest = Math.min(...candles.map((candle) => candle.low))
  const highest = Math.max(...candles.map((candle) => candle.high))
  return priceScale(lowest, highest, height)
}

export function isRising(candle: WeeklyCandle): boolean {
  return candle.close >= candle.open
}

// 캔들 한 칸을 1로 보았을 때의 몸통 폭. 캔들이 적어도 지나치게 굵어지지 않게 한다
export function bodyWidth(candleCount: number, chartWidth: number, ratio: number, maxWidth: number): number {
  return Math.min(ratio, (maxWidth * candleCount) / chartWidth)
}
