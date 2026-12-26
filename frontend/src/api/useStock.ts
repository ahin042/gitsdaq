import { useEffect, useState } from 'react'
import { loadStock, peekStock, type StockResult } from './stockStore.ts'

// 첫 화면에서 미리 받아 둔 결과가 있으면 바로 쓴다. 아직 없으면 result가 null이다
// 다른 아이디로 바뀔 때는 쓰는 컴포넌트에 key를 주어 처음 상태부터 시작한다
export function useStock(login: string) {
  const [result, setResult] = useState<StockResult | null>(() => peekStock(login))
  const [retrying, setRetrying] = useState(false)
  const waiting = result === null || retrying

  useEffect(() => {
    if (!waiting) {
      return
    }
    let active = true
    void loadStock(login).then((next) => {
      if (active) {
        setResult(next)
        setRetrying(false)
      }
    })
    return () => {
      active = false
    }
  }, [login, waiting])

  return { result, retrying, retry: () => setRetrying(true) }
}
