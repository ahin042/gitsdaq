export const SCREENS = ['price', 'chart', 'contributions', 'move', 'report'] as const

export type Screen = (typeof SCREENS)[number]

export type Route = { name: 'home' } | { name: 'stock'; login: string; screen: Screen }

// 주소는 #/아이디/화면 모양이다. 어느 정적 호스팅에서도 새로고침이 된다
export function parseRoute(hash: string): Route {
  const [login = '', screen] = hash.replace(/^#?\/?/, '').split('/')
  const decoded = decode(login)
  if (!decoded) {
    return { name: 'home' }
  }
  return { name: 'stock', login: decoded, screen: SCREENS.find((known) => known === screen) ?? 'price' }
}

export function stockPath(login: string, screen: Screen = 'price'): string {
  return `#/${encodeURIComponent(login)}/${screen}`
}

export const HOME_PATH = '#/'

function decode(value: string): string {
  try {
    return decodeURIComponent(value)
  } catch {
    return ''
  }
}
