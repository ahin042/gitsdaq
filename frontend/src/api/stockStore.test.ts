import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'

const fetchMock = vi.fn<typeof fetch>()
const listed = () => new Response('{"listed":false}', { status: 200 })

// 저장소가 모듈 안에 있어 테스트마다 새로 불러온다
async function freshStore() {
  vi.resetModules()
  return import('./stockStore.ts')
}

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
})

afterEach(() => {
  vi.useRealTimers()
  vi.unstubAllGlobals()
})

describe('stockStore', () => {
  it('받아 둔 결과는 기다리지 않고 꺼내며 대소문자를 구분하지 않는다', async () => {
    fetchMock.mockImplementation(async () => listed())
    const { loadStock, peekStock } = await freshStore()

    expect(peekStock('octocat')).toBeNull()
    await loadStock('octocat')

    expect(peekStock('OctoCat')).toEqual({ status: 'success', stock: { listed: false } })
  })

  it('같은 아이디를 동시에 불러도 요청은 한 번만 보낸다', async () => {
    fetchMock.mockImplementation(async () => listed())
    const { loadStock } = await freshStore()

    await Promise.all([loadStock('octocat'), loadStock('octocat')])
    await loadStock('octocat')

    expect(fetchMock).toHaveBeenCalledTimes(1)
  })

  it('실패한 결과는 다음에 다시 조회한다', async () => {
    fetchMock.mockRejectedValueOnce(new TypeError('연결 끊김'))
    fetchMock.mockImplementation(async () => listed())
    const { loadStock } = await freshStore()

    await expect(loadStock('octocat')).resolves.toEqual({ status: 'error', code: 'UNAVAILABLE' })
    await expect(loadStock('octocat')).resolves.toMatchObject({ status: 'success' })
  })

  it('5분이 지난 결과는 쓰지 않는다', async () => {
    vi.useFakeTimers()
    fetchMock.mockImplementation(async () => listed())
    const { loadStock, peekStock } = await freshStore()

    await loadStock('octocat')
    vi.advanceTimersByTime(5 * 60 * 1000)

    expect(peekStock('octocat')).toBeNull()
  })
})
