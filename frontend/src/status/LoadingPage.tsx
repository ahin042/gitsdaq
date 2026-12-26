import { Logo } from '../layout/Logo.tsx'
import './LoadingPage.css'

// 결과 주소로 바로 들어왔을 때만 보인다. 금방 끝나면 안내 없이 지나간다
export function LoadingPage({ login }: { login: string }) {
  return (
    <div data-theme="paper" aria-busy="true">
      <Logo />
      <p className="loading-text">@{login}의 1년 기록을 확인하고 있습니다.</p>
    </div>
  )
}
