import { describe, expect, it } from 'vitest'
import { monthDay, percent, signedPercent, won } from './format.ts'

describe('format', () => {
  it('가격은 보여줄 때만 반올림한다', () => {
    expect(won(32966.4)).toBe('32,966원')
    expect(won(999.5)).toBe('1,000원')
  })

  it('비율은 소수 첫째 자리까지 쓴다', () => {
    expect(percent(2.2966)).toBe('229.7%')
    expect(percent(-0.265)).toBe('26.5%')
    expect(percent(12.345)).toBe('1,234.5%')
  })

  it('반올림해 0이 되면 부호를 붙이지 않는다', () => {
    expect(signedPercent(1.1906)).toBe('+119.1%')
    expect(signedPercent(-0.495)).toBe('-49.5%')
    expect(signedPercent(-0.0001)).toBe('0.0%')
  })

  it('날짜는 월과 일만 쓴다', () => {
    expect(monthDay('2026-07-09')).toBe('7월 9일')
  })
})
