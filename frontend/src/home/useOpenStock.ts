import { useEffect, useRef, useState } from 'react'
import { loadStock } from '../api/stockStore.ts'
import { stockPath } from '../routing/route.ts'

// 결과를 다 받은 뒤에 화면을 옮겨 중간에 빈 화면이 끼지 않게 한다
export function useOpenStock() {
  const [opening, setOpening] = useState(false)
  const lastRequest = useRef(0)

  useEffect(
    () => () => {
      // 기다리는 동안 다른 화면으로 떠났으면 뒤늦게 끌고 오지 않는다
      lastRequest.current += 1
    },
    [],
  )

  async function open(login: string) {
    lastRequest.current += 1
    const request = lastRequest.current
    setOpening(true)
    await loadStock(login)
    if (request === lastRequest.current) {
      window.location.hash = stockPath(login)
    }
  }

  return { opening, open }
}
