import type { Profile, StockAnalysis } from '../../api/types.ts'
import { indexStyle } from '../../motion/indexStyle.ts'
import { CardPanel } from '../card/CardPanel.tsx'
import { reportContent } from './reportContent.ts'
import './ReportPage.css'

const LONG_OPINION = 4

export function ReportPage({ profile, analysis }: { profile: Profile; analysis: StockAnalysis }) {
  const { opinion, phrase, rows } = reportContent(analysis)
  return (
    <main className="report" data-opinion={analysis.opinion}>
      <div className="report-main">
        <h1>
          <span className="report-label">투자의견</span>
          <strong className="report-opinion" data-long={opinion.length >= LONG_OPINION}>
            {opinion}
          </strong>
        </h1>
        <p className="report-phrase">{phrase}</p>
        <dl className="report-rows">
          {rows.map(({ label, value, tone }, index) => (
            <div key={label} style={indexStyle(index)}>
              <dt>{label}</dt>
              <dd data-tone={tone}>{value}</dd>
            </div>
          ))}
        </dl>
        <p className="report-notice">가상 주가이며 실제 투자와 관계없습니다.</p>
      </div>
      <CardPanel login={profile.login} opinion={analysis.opinion} />
    </main>
  )
}
