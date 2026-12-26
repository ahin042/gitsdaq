import type { Opinion } from '../../api/types.ts'

export type CardColor = 'light' | 'dark'

export function cardPath(login: string, color: CardColor): string {
  return `/card/${encodeURIComponent(login)}?theme=${color}`
}

// README에 붙여넣는 마크다운. origin은 이 사이트의 주소다
export function cardCode(origin: string, login: string, color: CardColor): string {
  return `![Gitsdaq](${origin}${cardPath(login, color)})`
}

// 프로필 README는 아이디와 이름이 같은 저장소에 있다
export function profileReadmeUrl(login: string): string {
  const name = encodeURIComponent(login)
  return `https://github.com/${name}/${name}`
}

// 거래정지 리포트는 배경이 검어 블랙 카드를 먼저 보여준다
export function defaultCardColor(opinion: Opinion): CardColor {
  return opinion === 'SUSPENDED' ? 'dark' : 'light'
}
