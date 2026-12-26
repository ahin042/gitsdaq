import { useState, type SubmitEvent } from 'react'
import { Logo } from '../layout/Logo.tsx'
import { normalizeLogin } from '../routing/login.ts'
import { HeroCandles } from './HeroCandles.tsx'
import { useOpenStock } from './useOpenStock.ts'
import './HomePage.css'

export function HomePage() {
  const [input, setInput] = useState('')
  const [invalid, setInvalid] = useState(false)
  const { opening, open } = useOpenStock()

  function submit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const login = normalizeLogin(input)
    setInvalid(login === null)
    if (login !== null) {
      void open(login)
    }
  }

  return (
    <div className="home" data-theme="paper">
      <HeroCandles className="home-candles" />
      <Logo />
      <main className="home-main">
        <h1 className="home-title">
          내 깃허브가
          <br />
          주식이라면
        </h1>
        <p className="home-description">1년 동안의 GitHub 활동을 주가 차트로 바꿔드립니다.</p>
        <form className="home-form" onSubmit={submit} aria-busy={opening} noValidate>
          <label className="home-field">
            <span aria-hidden="true">@</span>
            <input
              value={input}
              onChange={(event) => setInput(event.target.value)}
              placeholder="GitHub 아이디"
              aria-label="GitHub 아이디"
              aria-invalid={invalid}
              aria-describedby={invalid ? 'login-error' : undefined}
              autoCapitalize="none"
              autoComplete="off"
              spellCheck={false}
              readOnly={opening}
            />
          </label>
          <button type="submit" disabled={opening}>
            {opening ? '상장 중' : '상장하기'}
          </button>
        </form>
        {invalid && (
          <p className="home-error" id="login-error" role="alert">
            GitHub 아이디를 확인해 주세요. 영문, 숫자, 하이픈(-)만 쓸 수 있습니다.
          </p>
        )}
      </main>
      <footer className="home-footer">
        <p>공개된 활동만 사용하며, 로그인은 필요 없습니다.</p>
        <p>가상 주가이며 실제 투자와 관계없습니다.</p>
      </footer>
    </div>
  )
}
