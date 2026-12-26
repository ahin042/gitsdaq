import { describe, expect, it } from 'vitest'
import { normalizeLogin } from './login.ts'

describe('normalizeLogin', () => {
  it.each(['octocat', ' octocat ', '@octocat'])('"%s"에서 아이디만 꺼낸다', (input) => {
    expect(normalizeLogin(input)).toBe('octocat')
  })

  it.each(['', '@', '-octocat', 'octo cat', '깃허브', 'a'.repeat(40)])('"%s"는 받지 않는다', (input) => {
    expect(normalizeLogin(input)).toBeNull()
  })
})
