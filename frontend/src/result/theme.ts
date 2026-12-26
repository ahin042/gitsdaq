import type { Opinion } from '../api/types.ts'
import type { Screen } from '../routing/route.ts'

export type Theme = 'paper' | 'up' | 'down' | 'halt' | 'new'

const OPINION_THEMES: Record<Opinion, Theme> = {
  SUSPENDED: 'halt',
  NEWLY_LISTED: 'new',
  STRONG_BUY: 'up',
  BUY: 'up',
  HOLD: 'paper',
  SELL: 'down',
}

// 차트와 기여 내역은 늘 흰 배경이고, 매수 리포트만 현재가와 달리 흰 배경이다
export function themeOf(screen: Screen, opinion: Opinion): Theme {
  if (screen === 'chart' || screen === 'contributions') {
    return 'paper'
  }
  if (screen === 'report' && opinion === 'BUY') {
    return 'paper'
  }
  return OPINION_THEMES[opinion]
}
