import type { WeeklyCandle } from '../api/types.ts'
import { monthOf } from '../text/format.ts'

export interface MonthMark {
  index: number
  month: number
}

// 달이 바뀌는 첫 주에만 표시한다. 첫 주 바로 다음에 달이 바뀌면 글자가 겹쳐 첫 주는 뺀다
export function monthMarks(candles: WeeklyCandle[]): MonthMark[] {
  const marks = candles
    .map((candle, index) => ({ index, month: monthOf(candle.from) }))
    .filter(({ index, month }) => index === 0 || month !== monthOf(candles[index - 1].from))
  return marks.length > 1 && marks[1].index < 2 ? marks.slice(1) : marks
}
