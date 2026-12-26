import type { Profile, StockAnalysis } from '../../api/types.ts'
import { PriceLine } from '../../chart/PriceLine.tsx'
import { fitStyle } from '../../text/fit.ts'
import { percent, won } from '../../text/format.ts'
import { RisingText } from '../../text/RisingText.tsx'
import './PricePage.css'

export function PricePage({ profile, analysis }: { profile: Profile; analysis: StockAnalysis }) {
  const price = won(analysis.price.current)
  return (
    <main className="price">
      <h1>
        <span className="price-owner">@{profile.login}의 현재가</span>
        <strong className="price-current" style={fitStyle(price)}>
          <RisingText text={price} durationMs={800} />
        </strong>
      </h1>
      <p className="price-change">{changeText(analysis.price.returnRate)}</p>
      <PriceLine className="price-line" prices={analysis.prices.map((day) => day.price)} />
    </main>
  )
}

function changeText(returnRate: number): string {
  const rate = percent(returnRate)
  if (rate === '0.0%') {
    return '상장가 10,000원과 같습니다.'
  }
  return `상장가 10,000원에서 ${rate} ${returnRate > 0 ? '올랐습니다' : '내렸습니다'}.`
}
