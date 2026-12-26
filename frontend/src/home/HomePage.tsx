import { useEffect, useState, type MouseEvent, type SubmitEvent } from 'react'
import { loadStock } from '../api/stockStore.ts'
import { Logo } from '../layout/Logo.tsx'
import { normalizeLogin } from '../routing/login.ts'
import { stockPath } from '../routing/route.ts'
import { HeroCandles } from './HeroCandles.tsx'
import { useOpenStock } from './useOpenStock.ts'
import './HomePage.css'

const SAMPLE_LOGIN = 'ahin042'

export function HomePage() {
  const [input, setInput] = useState('')
  const [invalid, setInvalid] = useState(false)
  const { opening, open } = useOpenStock()

  // 샘플은 누르자마자 보이도록 미리 받아 둔다
  useEffect(() => {
    void loadStock(SAMPLE_LOGIN)
  }, [])

  function submit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const login = normalizeLogin(input)
    setInvalid(login === null)
    if (login !== null) {
      void open(login)
    }
  }

  function openSample(event: MouseEvent<HTMLAnchorElement>) {
    // 새 탭으로 여는 클릭은 브라우저에 맡긴다
    if (event.metaKey || event.ctrlKey || event.shiftKey) {
      return
    }
    event.preventDefault()
    void open(SAMPLE_LOGIN)
  }

  return (
    <div className="home" data-theme="paper">
      <HeroCandles className="home-candles" />
      <Logo />
      <main className="home-main">
        <h1 className="home-title">
          내 커밋이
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
        <a className="home-sample" href={stockPath(SAMPLE_LOGIN)} onClick={openSample}>
          샘플 먼저 보기
        </a>
      </main>
      <footer className="home-footer">
        <p>공개된 활동만 사용하며, 로그인은 필요 없습니다.</p>
        <p>가상 주가이며 실제 투자와 관계없습니다.</p>
      </footer>
    </div>
  )
}
