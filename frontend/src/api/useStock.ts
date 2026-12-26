import { useEffect, useState } from 'react'
import { fetchStock, StockApiError, type StockErrorCode } from './client.ts'
import type { Stock } from './types.ts'

type StockState =
  | { status: 'loading' }
  | { status: 'error'; code: StockErrorCode }
  | { status: 'success'; stock: Stock }

// 다른 아이디로 바뀔 때는 쓰는 컴포넌트에 key를 주어 처음 상태부터 시작한다
export function useStock(login: string) {
  const [state, setState] = useState<StockState>({ status: 'loading' })
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    fetchStock(login, controller.signal)
      .then((stock): StockState => ({ status: 'success', stock }))
      .catch(
        (error: unknown): StockState => ({
          status: 'error',
          code: error instanceof StockApiError ? error.code : 'UNAVAILABLE',
        }),
      )
      .then((next) => {
        if (!controller.signal.aborted) {
          setState(next)
        }
      })
    return () => controller.abort()
  }, [login, attempt])

  function retry() {
    setState({ status: 'loading' })
    setAttempt((count) => count + 1)
  }

  return { state, retry }
}
