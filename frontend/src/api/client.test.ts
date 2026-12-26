import { afterEach, describe, expect, it, vi } from 'vitest'
import { fetchStock } from './client.ts'

function respond(body: string, status: number) {
  const fetchMock = vi.fn(async () => new Response(body, { status }))
  vi.stubGlobal('fetch', fetchMock)
  return fetchMock
}

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('fetchStock', () => {
  it('아이디를 주소에 안전하게 넣고 결과를 돌려준다', async () => {
    const fetchMock = respond('{"listed":false}', 200)

    await expect(fetchStock('a/b')).resolves.toEqual({ listed: false })
    expect(fetchMock).toHaveBeenCalledWith('/api/stocks/a%2Fb', { signal: undefined })
  })

  it('서버가 알려준 오류 종류를 전달한다', async () => {
    respond('{"code":"USER_NOT_FOUND","message":"없음"}', 404)

    await expect(fetchStock('nobody')).rejects.toMatchObject({ code: 'USER_NOT_FOUND' })
  })

  it('알 수 없는 오류 응답은 조회 불가로 본다', async () => {
    respond('', 502)
    await expect(fetchStock('octocat')).rejects.toMatchObject({ code: 'UNAVAILABLE' })

    respond('{"code":"SOMETHING_ELSE"}', 500)
    await expect(fetchStock('octocat')).rejects.toMatchObject({ code: 'UNAVAILABLE' })
  })
})
