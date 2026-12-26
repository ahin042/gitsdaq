import type { ContributionTotals } from '../../api/types.ts'
import { count } from '../../text/format.ts'

// 비공개 기여는 프로필에 공개한 사람만 있으므로 있을 때만 보여준다
export function breakdownOf(totals: ContributionTotals): { label: string; value: string }[] {
  const rows = [
    { label: '커밋', value: `${count(totals.commits)}회` },
    { label: 'Pull Request', value: `${count(totals.pullRequests)}회` },
    { label: '코드 리뷰', value: `${count(totals.reviews)}회` },
    { label: '이슈', value: `${count(totals.issues)}회` },
    { label: '새 저장소', value: `${count(totals.repositories)}개` },
  ]
  return totals.restricted > 0 ? [...rows, { label: '비공개 기여', value: `${count(totals.restricted)}회` }] : rows
}
