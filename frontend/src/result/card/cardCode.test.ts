import { describe, expect, it } from 'vitest'
import { cardCode, defaultCardColor, profileReadmeUrl } from './cardCode.ts'

describe('cardCode', () => {
  it('고른 색의 카드 주소를 마크다운 이미지로 만든다', () => {
    expect(cardCode('https://gitsdaq.test', 'octocat', 'light')).toBe(
      '![Gitsdaq](https://gitsdaq.test/card/octocat?theme=light)',
    )
    expect(cardCode('https://gitsdaq.test', 'octocat', 'dark')).toContain('?theme=dark')
  })

  it('프로필 README 저장소 주소를 만든다', () => {
    expect(profileReadmeUrl('octocat')).toBe('https://github.com/octocat/octocat')
  })

  it('거래정지만 블랙 카드로 시작한다', () => {
    expect(defaultCardColor('SUSPENDED')).toBe('dark')
    expect(defaultCardColor('STRONG_BUY')).toBe('light')
  })
})
