import { describe, expect, it } from 'vitest'
import { breakdownOf } from './breakdown.ts'

const totals = { commits: 1338, pullRequests: 95, reviews: 6, issues: 70, repositories: 21, restricted: 0 }

describe('breakdownOf', () => {
  it('종류별 횟수를 순서대로 보여준다', () => {
    expect(breakdownOf(totals).map(({ label, value }) => `${label} ${value}`)).toEqual([
      '커밋 1,338회',
      'Pull Request 95회',
      '코드 리뷰 6회',
      '이슈 70회',
      '새 저장소 21개',
    ])
  })

  it('비공개 기여는 있을 때만 보여준다', () => {
    expect(breakdownOf({ ...totals, restricted: 866 }).at(-1)).toEqual({ label: '비공개 기여', value: '866회' })
  })
})
