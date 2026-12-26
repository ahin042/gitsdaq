import type { StockAnalysis } from '../../api/types.ts'
import { reportContent } from './reportContent.ts'
import './ReportPage.css'

const LONG_OPINION = 4

export function ReportPage({ analysis }: { analysis: StockAnalysis }) {
  const { opinion, phrase, rows } = reportContent(analysis)
  return (
    <main className="report" data-opinion={analysis.opinion}>
      <h1>
        <span className="report-label">투자의견</span>
        <strong className="report-opinion" data-long={opinion.length >= LONG_OPINION}>
          {opinion}
        </strong>
      </h1>
      <p className="report-phrase">{phrase}</p>
      <dl className="report-rows">
        {rows.map(({ label, value, tone }) => (
          <div key={label}>
            <dt>{label}</dt>
            <dd data-tone={tone}>{value}</dd>
          </div>
        ))}
      </dl>
      <p className="report-notice">가상 주가이며 실제 투자와 관계없습니다.</p>
    </main>
  )
}
