import type { Opinion, StockAnalysis } from '../../api/types.ts'
import { count, monthOf, signedPercent } from '../../text/format.ts'
import { isListedThisYear } from '../period.ts'

interface ReportRow {
  label: string
  value: string
  // 흰 배경의 매수 리포트에서만 색을 입힌다
  tone?: 'up' | 'down'
}

export interface ReportContent {
  opinion: string
  phrase: string
  rows: ReportRow[]
}

const OPINION_LABELS: Record<Opinion, string> = {
  SUSPENDED: '거래정지',
  NEWLY_LISTED: '신규 상장',
  STRONG_BUY: '강력 매수',
  BUY: '매수',
  HOLD: '보유',
  SELL: '매도',
}

export function reportContent(analysis: StockAnalysis): ReportContent {
  const { opinion, price, contributions, listedOn } = analysis
  const colored = opinion === 'BUY'
  return {
    opinion: OPINION_LABELS[opinion],
    phrase: phraseOf(analysis),
    rows: [
      {
        label: listedOn ? '상장 후 수익률' : '1년 수익률',
        value: signedPercent(price.returnRate),
        tone: colored ? 'up' : undefined,
      },
      keyRow(analysis),
      {
        label: contributionLabel(analysis),
        value: `${count(contributions.total)}회 · ${contributions.activeDays}일`,
      },
    ],
  }
}

function contributionLabel(analysis: StockAnalysis): string {
  if (analysis.opinion === 'NEWLY_LISTED') {
    return '지금까지 기여'
  }
  return isListedThisYear(analysis) ? '올해 기여' : '1년 기여'
}

// 투자의견을 가장 잘 설명하는 값을 하나 고른다
function keyRow({ opinion, price, contributions }: StockAnalysis): ReportRow {
  switch (opinion) {
    case 'SUSPENDED':
      return {
        label: '커밋이 멈춘 지',
        // 1년 내내 기여가 없으면 언제 멈췄는지 알 수 없다
        value: contributions.activeDays === 0 ? '1년 이상' : `${contributions.currentIdleDays}일째`,
      }
    case 'NEWLY_LISTED':
      return { label: '상장한 지', value: `${contributions.days}일째` }
    case 'STRONG_BUY':
      return { label: '최장 연속 기여', value: `${contributions.longestStreak}일` }
    case 'BUY':
      return { label: '가장 큰 급락', value: signedPercent(price.maxDrawdown), tone: 'down' }
    case 'HOLD':
      return { label: '가장 오래 쉰 기간', value: `${contributions.longestIdleDays}일` }
    case 'SELL':
      return { label: '최고가 대비', value: signedPercent(price.fromHighest) }
  }
}

function phraseOf(analysis: StockAnalysis): string {
  switch (analysis.opinion) {
    case 'SUSPENDED':
      return '마지막 커밋이 언제였는지\n기억나지 않는 종목'
    case 'NEWLY_LISTED':
      return '이제 막 첫 커밋을 올린\n기대주'
    case 'STRONG_BUY':
      return '갈수록 커밋이 쏟아지는\n역대급 급등주'
    case 'BUY':
      return '쉬면 떨어지지만,\n돌아오면 더 크게 오르는 종목'
    case 'HOLD':
      return '크게 오르지도, 떨어지지도 않는\n꾸준한 우량주'
    case 'SELL':
      return `${peakText(analysis)}\n계속 내려온 종목`
  }
}

const SEASONS = ['겨울', '봄', '여름', '가을']
const EARLY_DAYS = 7

// 가장 비쌌던 날의 계절을 쓴다. 시작하자마자 최고가였으면 오른 적이 없는 종목이다
function peakText({ prices }: StockAnalysis): string {
  const peak = prices.reduce((best, day, index) => (day.price > prices[best].price ? index : best), 0)
  if (peak < EARLY_DAYS) {
    return '한 번도 오르지 못하고'
  }
  return `${SEASONS[Math.floor((monthOf(prices[peak].date) % 12) / 3)]}에 반짝 오른 뒤`
}
