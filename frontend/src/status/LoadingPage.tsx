import { StatusPage } from './StatusPage.tsx'

export function LoadingPage({ login }: { login: string }) {
  return (
    <div aria-live="polite" aria-busy="true">
      <StatusPage title="상장을 준비하고 있습니다" description={`@${login}의 1년 활동을 불러오는 중입니다.`} />
    </div>
  )
}
