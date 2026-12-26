import { useStock } from '../api/useStock.ts'
import { Logo } from '../layout/Logo.tsx'
import type { Screen } from '../routing/route.ts'
import { ErrorPage } from '../status/ErrorPage.tsx'
import { LoadingPage } from '../status/LoadingPage.tsx'
import { UnlistedPage } from '../status/UnlistedPage.tsx'
import { screenLabel } from './labels.ts'
import { ScreenNav } from './ScreenNav.tsx'
import { themeOf } from './theme.ts'
import './ResultPage.css'

export function ResultPage({ login, screen }: { login: string; screen: Screen }) {
  const { state, retry } = useStock(login)

  if (state.status === 'loading') {
    return <LoadingPage login={login} />
  }
  if (state.status === 'error') {
    return <ErrorPage login={login} code={state.code} onRetry={retry} />
  }
  if (!state.stock.listed) {
    return <UnlistedPage login={state.stock.profile.login} />
  }

  const { profile, analysis } = state.stock
  const moveType = analysis.section.type
  return (
    <div className="result" data-theme={themeOf(screen, analysis.opinion)}>
      <Logo />
      <main className="result-main">
        <h1>
          @{profile.login}의 {screenLabel(screen, moveType)}
        </h1>
      </main>
      <ScreenNav login={profile.login} screen={screen} moveType={moveType} />
    </div>
  )
}
