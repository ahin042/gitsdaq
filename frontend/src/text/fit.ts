import type { CSSProperties } from 'react'

// 굵은 글꼴에서 자간을 줄였을 때의 글자 폭(em)으로, 넘치지 않는 글자 크기를 CSS에서 계산할 때 쓴다
function widthOf(character: string): number {
  if (/[,.]/.test(character)) {
    return 0.25
  }
  if (/[\d+-]/.test(character)) {
    return 0.56
  }
  return 0.9
}

export function textWidth(text: string): number {
  return [...text].reduce((sum, character) => sum + widthOf(character), 0)
}

export function fitStyle(text: string): CSSProperties {
  return { '--text-width': textWidth(text).toFixed(2) } as CSSProperties
}
