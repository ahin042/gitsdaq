import { describe, expect, it } from 'vitest'
import { parseRoute, stockPath } from './route.ts'

describe('parseRoute', () => {
  it.each(['', '#', '#/', '#/%E0%A4%A'])('아이디가 없는 주소 "%s"는 첫 화면이다', (hash) => {
    expect(parseRoute(hash)).toEqual({ name: 'home' })
  })

  it('아이디와 화면을 읽는다', () => {
    expect(parseRoute('#/octocat/chart')).toEqual({ name: 'stock', login: 'octocat', screen: 'chart' })
  })

  it.each(['#/octocat', '#/octocat/unknown'])('화면을 알 수 없는 주소 "%s"는 현재가를 보여준다', (hash) => {
    expect(parseRoute(hash)).toEqual({ name: 'stock', login: 'octocat', screen: 'price' })
  })

  it('만든 주소를 다시 읽으면 같은 값이 나온다', () => {
    expect(parseRoute(stockPath('a/b c', 'report'))).toEqual({
      name: 'stock',
      login: 'a/b c',
      screen: 'report',
    })
  })
})
