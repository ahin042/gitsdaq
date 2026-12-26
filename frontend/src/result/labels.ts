import type { MoveType } from '../api/types.ts'
import type { Screen } from '../routing/route.ts'

const MOVE_LABELS: Record<MoveType, string> = {
  SURGE: '급등 구간',
  PLUNGE: '급락 구간',
  SWING: '변동 구간',
}

export function screenLabel(screen: Screen, moveType: MoveType): string {
  switch (screen) {
    case 'price':
      return '현재가'
    case 'chart':
      return '1년 차트'
    case 'contributions':
      return '기여 내역'
    case 'move':
      return MOVE_LABELS[moveType]
    case 'report':
      return '리포트'
  }
}
