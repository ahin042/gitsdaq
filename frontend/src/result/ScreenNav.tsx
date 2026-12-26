import type { MoveType } from '../api/types.ts'
import { SCREENS, stockPath, type Screen } from '../routing/route.ts'
import { markNext } from '../routing/transition.ts'
import { screenLabel } from './labels.ts'
import './ScreenNav.css'

interface ScreenNavProps {
  login: string
  screen: Screen
  moveType: MoveType
}

export function ScreenNav({ login, screen, moveType }: ScreenNavProps) {
  const next = SCREENS[SCREENS.indexOf(screen) + 1]

  return (
    <footer className="screen-nav">
      <nav className="screen-tabs" aria-label="화면 이동">
        {SCREENS.map((item) => (
          <a key={item} href={stockPath(login, item)} aria-current={item === screen ? 'page' : undefined}>
            {screenLabel(item, moveType)}
          </a>
        ))}
      </nav>
      {next && (
        <a
          className="screen-next"
          href={stockPath(login, next)}
          onClick={() => markNext(stockPath(login, next))}
        >
          {screenLabel(next, moveType)} 보기
        </a>
      )}
    </footer>
  )
}
