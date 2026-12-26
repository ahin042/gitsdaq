import type { ContributionStats, StockAnalysis, WeeklyCandle } from '../../api/types.ts'
import { MonthAxis } from '../../chart/MonthAxis.tsx'
import { VolumeBars } from '../../chart/VolumeBars.tsx'
import { indexStyle } from '../../motion/indexStyle.ts'
import { fitStyle } from '../../text/fit.ts'
import { count } from '../../text/format.ts'
import { RisingText } from '../../text/RisingText.tsx'
import { isListedThisYear } from '../period.ts'
import { breakdownOf } from './breakdown.ts'
import './ContributionsPage.css'

export function ContributionsPage({ analysis }: { analysis: StockAnalysis }) {
  const { candles, contributions, totals, listedOn } = analysis
  const total = `${count(contributions.total)}회`
  const busiest = candles.reduce((best, candle, index) => (candle.volume > candles[best].volume ? index : best), 0)

  return (
    <main className="contributions">
      <div className="contributions-summary">
        <div>
          <h1>
            <span className="contributions-title">
              {isListedThisYear(analysis) ? '올해' : '1년 동안'} 기여한 횟수
            </span>
            <strong className="contributions-total" style={fitStyle(total)}>
              <RisingText text={total} durationMs={600} />
            </strong>
          </h1>
          <p className="contributions-days">{daysText(contributions, listedOn !== null)}</p>
        </div>
        <dl className="contributions-breakdown">
          {breakdownOf(totals).map(({ label, value }, index) => (
            <div key={label} style={indexStyle(index)}>
              <dt>{label}</dt>
              <dd>{value}</dd>
            </div>
          ))}
        </dl>
      </div>
      <div className="contributions-weeks">
        {candles[busiest].volume > 0 && <BusiestLabel candles={candles} index={busiest} />}
        <VolumeBars className="contributions-bars" candles={candles} height={210} label="주간 기여 수 막대" />
        <MonthAxis candles={candles} />
      </div>
    </main>
  )
}

function BusiestLabel({ candles, index }: { candles: WeeklyCandle[]; index: number }) {
  const center = `${((index + 0.5) / candles.length) * 100}%`
  return (
    <p className="contributions-busiest" style={{ left: `clamp(70px, ${center}, 100% - 70px)` }}>
      가장 활발한 주 {count(candles[index].volume)}회
    </p>
  )
}

function daysText({ days, activeDays, longestStreak }: ContributionStats, listed: boolean): string {
  if (activeDays === 0) {
    return '최근 1년 동안은 기여가 없습니다.'
  }
  if (listed) {
    return `첫 기여 이후 ${days}일 가운데 ${activeDays}일 동안 기여했습니다.`
  }
  return `${activeDays}일 동안 기여했고, 가장 길게는 ${longestStreak}일 연속으로 이어갔습니다.`
}
