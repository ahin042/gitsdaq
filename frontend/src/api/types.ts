// 날짜는 모두 YYYY-MM-DD, 비율은 0.1이 10%다

export type Opinion = 'SUSPENDED' | 'NEWLY_LISTED' | 'STRONG_BUY' | 'BUY' | 'HOLD' | 'SELL'

export type MoveType = 'SURGE' | 'PLUNGE' | 'SWING'

export interface Profile {
  login: string
  name: string | null
  avatarUrl: string
}

export interface PriceStats {
  current: number
  returnRate: number
  weekChangeRate: number
  highest: number
  lowest: number
  maxDrawdown: number
  fromHighest: number
}

export interface ContributionStats {
  total: number
  days: number
  activeDays: number
  dailyAverage: number
  longestStreak: number
  longestIdleDays: number
  currentIdleDays: number
  bestDay: { date: string; count: number }
}

export interface ContributionTotals {
  commits: number
  pullRequests: number
  reviews: number
  issues: number
  repositories: number
  // 비공개 저장소의 기여 수로, 종류는 알 수 없다
  restricted: number
}

export interface DailyPrice {
  date: string
  count: number
  changeRate: number
  price: number
}

export interface WeeklyCandle {
  from: string
  to: string
  open: number
  high: number
  low: number
  close: number
  volume: number
}

export interface MovingAverage {
  days: number
  points: { date: string; value: number }[]
}

export interface MoveSection {
  type: MoveType
  from: string
  to: string
  startPrice: number
  endPrice: number
  changeRate: number
  candles: WeeklyCandle[]
}

export interface StockAnalysis {
  from: string
  to: string
  // 첫 기여가 최근 1년 안에 있을 때만 있다
  listedOn: string | null
  opinion: Opinion
  price: PriceStats
  contributions: ContributionStats
  totals: ContributionTotals
  section: MoveSection
  prices: DailyPrice[]
  candles: WeeklyCandle[]
  movingAverages: MovingAverage[]
}

export type Stock =
  | { profile: Profile; listed: true; analysis: StockAnalysis }
  | { profile: Profile; listed: false; analysis: null }
