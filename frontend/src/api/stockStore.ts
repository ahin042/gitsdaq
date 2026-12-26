import { fetchStock, StockApiError, type StockErrorCode } from './client.ts'
import type { Stock } from './types.ts'

export type StockResult =
  | { status: 'success'; stock: Stock }
  | { status: 'error'; code: StockErrorCode }

const KEEP_MS = 5 * 60 * 1000

const results = new Map<string, { result: StockResult; loadedAt: number }>()
const pending = new Map<string, Promise<StockResult>>()

// GitHub 아이디는 대소문자를 구분하지 않는다
const keyOf = (login: string) => login.toLowerCase()

// 이미 받아 둔 결과를 기다리지 않고 꺼낸다
export function peekStock(login: string): StockResult | null {
  const saved = results.get(keyOf(login))
  return saved && Date.now() - saved.loadedAt < KEEP_MS ? saved.result : null
}

// 같은 아이디를 동시에 여러 번 불러도 요청은 한 번만 보낸다. 실패한 결과는 다시 조회한다
export function loadStock(login: string): Promise<StockResult> {
  const saved = peekStock(login)
  if (saved?.status === 'success') {
    return Promise.resolve(saved)
  }
  const key = keyOf(login)
  const running = pending.get(key)
  if (running) {
    return running
  }
  const request = requestStock(login).then((result) => {
    results.set(key, { result, loadedAt: Date.now() })
    pending.delete(key)
    return result
  })
  pending.set(key, request)
  return request
}

async function requestStock(login: string): Promise<StockResult> {
  try {
    return { status: 'success', stock: await fetchStock(login) }
  } catch (error) {
    return { status: 'error', code: error instanceof StockApiError ? error.code : 'UNAVAILABLE' }
  }
}
