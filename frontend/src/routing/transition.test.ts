import { describe, expect, it } from 'vitest'
import type { Route } from './route.ts'
import { markNext, takeNext, transitionOf } from './transition.ts'

const home: Route = { name: 'home' }
const price: Route = { name: 'stock', login: 'octocat', screen: 'price' }
const chart: Route = { name: 'stock', login: 'octocat', screen: 'chart' }

describe('transitionOf', () => {
  it('상장할 때와 다음 화면 버튼은 옆으로 민다', () => {
    expect(transitionOf(home, price, false)).toBe('push')
    expect(transitionOf(price, chart, true)).toBe('push')
  })

  it('탭과 첫 화면으로 돌아갈 때는 겹치며 바꾼다', () => {
    expect(transitionOf(price, chart, false)).toBe('dissolve')
    expect(transitionOf(chart, home, false)).toBe('dissolve')
  })

  it('적어 둔 다음 화면은 한 번만 쓴다', () => {
    markNext('#/octocat/chart')

    expect(takeNext()).toBe('#/octocat/chart')
    expect(takeNext()).toBeNull()
  })
})
