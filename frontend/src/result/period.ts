import type { StockAnalysis } from '../api/types.ts'

type Period = Pick<StockAnalysis, 'listedOn' | 'to'>

// 올해 상장했으면 모든 기여가 올해 것이라 '올해'라고 쓸 수 있다
export function isListedThisYear({ listedOn, to }: Period): boolean {
  return listedOn !== null && listedOn.slice(0, 4) === to.slice(0, 4)
}
