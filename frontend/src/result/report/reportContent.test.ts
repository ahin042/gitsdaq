import { describe, expect, it } from 'vitest'
import type { Opinion, StockAnalysis } from '../../api/types.ts'
import { reportContent } from './reportContent.ts'

function analysisOf(opinion: Opinion, changes: Partial<StockAnalysis> = {}): StockAnalysis {
  return {
    from: '2025-12-27',
    to: '2026-12-26',
    listedOn: null,
    opinion,
    price: {
      current: 19_381,
      returnRate: 0.938,
      weekChangeRate: -0.0336,
      highest: 25_715,
      lowest: 8_757,
      maxDrawdown: -0.495,
      fromHighest: -0.813,
    },
    contributions: {
      total: 1897,
      days: 365,
      activeDays: 237,
      dailyAverage: 5.2,
      longestStreak: 47,
      longestIdleDays: 12,
      currentIdleDays: 78,
      bestDay: { date: '2026-11-10', count: 20 },
    },
    totals: { commits: 0, pullRequests: 0, reviews: 0, issues: 0, repositories: 0, restricted: 0 },
    section: {
      type: 'SURGE',
      from: '2026-08-30',
      to: '2026-10-03',
      startPrice: 1,
      endPrice: 2,
      changeRate: 1,
      candles: [],
    },
    prices: [],
    candles: [],
    movingAverages: [],
    ...changes,
  }
}

const pricesPeakingAt = (peak: number, date: string) =>
  Array.from({ length: 20 }, (_, index) => ({
    date: index === peak ? date : '2026-01-01',
    count: 0,
    changeRate: 0,
    price: index === peak ? 20_000 : 10_000,
  }))

describe('reportContent', () => {
  it('매수는 수익률과 가장 큰 급락에 색을 입힌다', () => {
    expect(reportContent(analysisOf('BUY'))).toEqual({
      opinion: '매수',
      phrase: '쉬면 떨어지지만,\n돌아오면 더 크게 오르는 종목',
      rows: [
        { label: '1년 수익률', value: '+93.8%', tone: 'up' },
        { label: '가장 큰 급락', value: '-49.5%', tone: 'down' },
        { label: '1년 기여', value: '1,897회 · 237일' },
      ],
    })
  })

  it.each<[Opinion, string, string]>([
    ['STRONG_BUY', '최장 연속 기여', '47일'],
    ['HOLD', '가장 오래 쉰 기간', '12일'],
    ['SUSPENDED', '커밋이 멈춘 지', '78일째'],
    ['NEWLY_LISTED', '상장한 지', '365일째'],
  ])('%s의 근거로 %s을 보여준다', (opinion, label, value) => {
    expect(reportContent(analysisOf(opinion)).rows[1]).toEqual({ label, value })
  })

  it('1년 내내 기여가 없으면 멈춘 날을 단정하지 않는다', () => {
    const analysis = analysisOf('SUSPENDED')
    analysis.contributions.activeDays = 0

    expect(reportContent(analysis).rows[1].value).toBe('1년 이상')
  })

  it('올해 상장했으면 올해 기여라고 쓴다', () => {
    const labels = (listedOn: string) =>
      reportContent(analysisOf('STRONG_BUY', { listedOn })).rows.map((row) => row.label)

    expect(labels('2026-04-01')).toEqual(['상장 후 수익률', '최장 연속 기여', '올해 기여'])
    expect(labels('2025-12-30')).toEqual(['상장 후 수익률', '최장 연속 기여', '1년 기여'])
  })

  it('매도 문구에는 최고가였던 계절을 쓴다', () => {
    const phrase = (peak: number, date: string) =>
      reportContent(analysisOf('SELL', { prices: pricesPeakingAt(peak, date) })).phrase

    expect(phrase(10, '2026-04-10')).toBe('봄에 반짝 오른 뒤\n계속 내려온 종목')
    expect(phrase(10, '2026-12-10')).toBe('겨울에 반짝 오른 뒤\n계속 내려온 종목')
    expect(phrase(0, '2026-04-10')).toBe('한 번도 오르지 못하고\n계속 내려온 종목')
  })
})
