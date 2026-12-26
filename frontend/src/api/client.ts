import type { Stock } from './types.ts'

const ERROR_CODES = [
  'INVALID_LOGIN',
  'USER_NOT_FOUND',
  'RATE_LIMITED',
  'NOT_AUTHORIZED',
  'UNAVAILABLE',
] as const

export type StockErrorCode = (typeof ERROR_CODES)[number]

export class StockApiError extends Error {
  readonly code: StockErrorCode

  constructor(code: StockErrorCode) {
    super(code)
    this.name = 'StockApiError'
    this.code = code
  }
}

export async function fetchStock(login: string, signal?: AbortSignal): Promise<Stock> {
  const response = await fetch(`/api/stocks/${encodeURIComponent(login)}`, { signal })
  if (!response.ok) {
    throw new StockApiError(await readErrorCode(response))
  }
  return (await response.json()) as Stock
}

// 서버가 꺼져 있으면 본문이 JSON이 아닐 수 있다
async function readErrorCode(response: Response): Promise<StockErrorCode> {
  const body: unknown = await response.json().catch(() => null)
  const code = body !== null && typeof body === 'object' && 'code' in body ? body.code : null
  return ERROR_CODES.find((known) => known === code) ?? 'UNAVAILABLE'
}
