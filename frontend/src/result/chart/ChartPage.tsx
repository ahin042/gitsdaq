import type { StockAnalysis, WeeklyCandle } from '../../api/types.ts'
import { AverageLegend } from '../../chart/AverageLegend.tsx'
import { CandleChart } from '../../chart/CandleChart.tsx'
import { MonthAxis } from '../../chart/MonthAxis.tsx'
import { MovingAverageLines } from '../../chart/MovingAverageLines.tsx'
import { placePriceLabel } from '../../chart/priceLabel.ts'
import { candleScale } from '../../chart/scale.ts'
import { VolumeBars } from '../../chart/VolumeBars.tsx'
import { textWidth } from '../../text/fit.ts'
import { monthDay, won } from '../../text/format.ts'
import './ChartPage.css'

const CHART_WIDTH = 1152
const CHART_HEIGHT = 320
const VOLUME_HEIGHT = 66
const LABEL_FONT_SIZE = 15

export function ChartPage({ analysis }: { analysis: StockAnalysis }) {
  const { candles, movingAverages, listedOn } = analysis
  const scaleY = candleScale(candles, CHART_HEIGHT)
  const highestIndex = indexOfBest(candles, (candle) => candle.high)
  const lowestIndex = indexOfBest(candles, (candle) => -candle.low)
  const labels = [
    { kind: 'highest' as const, index: highestIndex, text: `최고 ${priceText(candles[highestIndex], 'high')}` },
    { kind: 'lowest' as const, index: lowestIndex, text: `최저 ${priceText(candles[lowestIndex], 'low')}` },
  ]
  // 상장 첫날처럼 움직임이 없으면 최고와 최저가 같아 하나만 쓴다
  if (candles[highestIndex].high === candles[lowestIndex].low) {
    labels.pop()
  }

  return (
    <main className="chart">
      <h1>{listedOn ? '상장 후 이렇게 움직였습니다' : '1년 동안 이렇게 움직였습니다'}</h1>
      <AverageLegend days={movingAverages.map((average) => average.days)} />
      <div className="chart-prices">
        <CandleChart
          className="chart-candles"
          candles={candles}
          scaleY={scaleY}
          height={CHART_HEIGHT}
          label={`주봉 차트. ${labels.map((label) => label.text).join(', ')}`}
        >
          <MovingAverageLines averages={movingAverages} candles={candles} scaleY={scaleY} />
        </CandleChart>
        {labels.map(({ kind, index, text }) => {
          const { x, y } = placePriceLabel({
            candles,
            index,
            kind,
            labelWidth: textWidth(text) * LABEL_FONT_SIZE,
            chartWidth: CHART_WIDTH,
            scaleY,
          })
          return (
            <span
              key={kind}
              className={`chart-label chart-label-${kind}`}
              style={{ left: `${(x / CHART_WIDTH) * 100}%`, top: y }}
              aria-hidden="true"
            >
              {text}
            </span>
          )
        })}
      </div>
      <p className="chart-volume-title">거래량 (주간 기여 수)</p>
      <VolumeBars className="chart-volume" candles={candles} height={VOLUME_HEIGHT} label="주간 기여 수 막대" />
      <MonthAxis candles={candles} />
    </main>
  )
}

function indexOfBest(candles: WeeklyCandle[], valueOf: (candle: WeeklyCandle) => number): number {
  return candles.reduce((best, candle, index) => (valueOf(candle) > valueOf(candles[best]) ? index : best), 0)
}

function priceText(candle: WeeklyCandle, side: 'high' | 'low'): string {
  return `${won(candle[side])} (${monthDay(candle.from)} 주)`
}
