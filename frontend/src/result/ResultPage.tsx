import { useEffect } from 'react'
import { useStock } from '../api/useStock.ts'
import { Logo } from '../layout/Logo.tsx'
import type { Screen } from '../routing/route.ts'
import { ErrorPage } from '../status/ErrorPage.tsx'
import { LoadingPage } from '../status/LoadingPage.tsx'
import { UnlistedPage } from '../status/UnlistedPage.tsx'
import { ScreenNav } from './ScreenNav.tsx'
import { StockScreen } from './StockScreen.tsx'
import { themeOf } from './theme.ts'
import './ResultPage.css'

export function ResultPage({ login, screen }: { login: string; screen: Screen }) {
  const { result, retrying, retry } = useStock(login)

  // 화면을 옮기면 새 화면의 처음부터 보이게 한다
  useEffect(() => {
    window.scrollTo(0, 0)
  }, [screen])

  if (result === null) {
    return <LoadingPage login={login} />
  }
  if (result.status === 'error') {
    return <ErrorPage login={login} code={result.code} retrying={retrying} onRetry={retry} />
  }
  if (!result.stock.listed) {
    return <UnlistedPage login={result.stock.profile.login} />
  }

  const { profile, analysis } = result.stock
  return (
    <div className="result" data-theme={themeOf(screen, analysis.opinion)}>
      <Logo />
      <StockScreen screen={screen} profile={profile} analysis={analysis} />
      <ScreenNav login={profile.login} screen={screen} moveType={analysis.section.type} />
    </div>
  )
}
