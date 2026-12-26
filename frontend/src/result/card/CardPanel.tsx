import { useState } from 'react'
import type { Opinion } from '../../api/types.ts'
import { cardCode, cardPath, defaultCardColor, profileReadmeUrl, type CardColor } from './cardCode.ts'
import { CardColorPicker } from './CardColorPicker.tsx'
import { useCopy } from './useCopy.ts'
import './CardPanel.css'

const COLORS: CardColor[] = ['light', 'dark']

export function CardPanel({ login, opinion }: { login: string; opinion: Opinion }) {
  const [color, setColor] = useState(() => defaultCardColor(opinion))
  const code = cardCode(window.location.origin, login, color)
  const { status, copy } = useCopy(code)
  const copied = status === 'copied'

  return (
    <section className="card-panel" data-opinion={opinion} aria-label="README 카드">
      <div className="card-preview">
        {/* 색을 바꿀 때 기다리지 않도록 두 장을 함께 불러온다 */}
        {COLORS.map((value) => (
          <img
            key={value}
            src={cardPath(login, value)}
            width={560}
            height={446}
            alt={`@${login}의 주식 카드`}
            hidden={value !== color}
          />
        ))}
      </div>
      <div className="card-actions">
        <CardColorPicker value={color} onChange={setColor} />
        <button type="button" data-copied={copied} onClick={copy}>
          {copied ? '복사했습니다' : 'GitHub 포트폴리오에 추가하기'}
        </button>
      </div>
      <div className="card-guide" aria-live="polite">
        {copied ? (
          <ol className="card-steps">
            <li>
              <a href={profileReadmeUrl(login)} target="_blank" rel="noreferrer">
                1. 프로필 README 열기
              </a>
            </li>
            <li>2. 붙여넣기</li>
            <li>3. 저장</li>
          </ol>
        ) : (
          <code className="card-code">{code}</code>
        )}
        {status === 'failed' && (
          <p className="card-failed">자동으로 복사하지 못했습니다. 위 코드를 선택해 복사해 주세요.</p>
        )}
      </div>
    </section>
  )
}
