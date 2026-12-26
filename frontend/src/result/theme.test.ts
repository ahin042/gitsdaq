import { describe, expect, it } from 'vitest'
import { themeOf } from './theme.ts'

describe('themeOf', () => {
  it('현재가는 투자의견 색을 쓴다', () => {
    expect(themeOf('price', 'STRONG_BUY')).toBe('up')
    expect(themeOf('price', 'BUY')).toBe('up')
    expect(themeOf('price', 'HOLD')).toBe('paper')
    expect(themeOf('price', 'SELL')).toBe('down')
    expect(themeOf('price', 'SUSPENDED')).toBe('halt')
    expect(themeOf('price', 'NEWLY_LISTED')).toBe('new')
  })

  it('차트와 기여 내역은 늘 흰 배경이다', () => {
    expect(themeOf('chart', 'SELL')).toBe('paper')
    expect(themeOf('contributions', 'SUSPENDED')).toBe('paper')
  })

  it('매수 리포트만 흰 배경이고 강력 매수 리포트는 빨간 배경이다', () => {
    expect(themeOf('report', 'BUY')).toBe('paper')
    expect(themeOf('report', 'STRONG_BUY')).toBe('up')
  })
})
