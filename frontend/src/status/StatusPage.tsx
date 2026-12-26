import type { ReactNode } from 'react'
import { Logo } from '../layout/Logo.tsx'
import './StatusPage.css'

interface StatusPageProps {
  title: string
  description: string
  children?: ReactNode
}

// 결과를 보여줄 수 없을 때 쓰는 안내 화면의 공통 모양
export function StatusPage({ title, description, children }: StatusPageProps) {
  return (
    <div className="status" data-theme="paper">
      <Logo />
      <main className="status-main">
        <h1>{title}</h1>
        <p>{description}</p>
        {children && <div className="status-actions">{children}</div>}
      </main>
    </div>
  )
}
