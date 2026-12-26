import type { CSSProperties } from 'react'

// 차례로 나타나는 요소의 순서를 CSS에 넘긴다
export function indexStyle(index: number): CSSProperties {
  return { '--index': index } as CSSProperties
}
