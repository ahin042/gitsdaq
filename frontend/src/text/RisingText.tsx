import type { CSSProperties } from 'react'
import { indexStyle } from '../motion/indexStyle.ts'
import './RisingText.css'

interface RisingTextProps {
  text: string
  // 첫 글자가 움직이기 시작해 마지막 글자가 멈출 때까지의 시간
  durationMs: number
}

// 한 글자씩 아래에서 올라온다. 화면 낭독기에는 나누지 않은 글자를 읽어준다
export function RisingText({ text, durationMs }: RisingTextProps) {
  const characters = [...text]
  const step = `${(durationMs / (characters.length + 1)).toFixed(1)}ms`
  return (
    <>
      <span className="rising-text-label">{text}</span>
      <span className="rising-text" style={{ '--step': step } as CSSProperties} aria-hidden="true">
        {characters.map((character, index) => (
          <span key={index} style={indexStyle(index)}>
            {character}
          </span>
        ))}
      </span>
    </>
  )
}
