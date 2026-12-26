import { useState } from 'react'

type CopyStatus = 'idle' | 'copied' | 'failed'

// 코드가 바뀌면 복사하기 전 상태로 돌아간다
export function useCopy(text: string) {
  const [last, setLast] = useState<{ text: string; status: CopyStatus } | null>(null)

  async function copy() {
    try {
      await navigator.clipboard.writeText(text)
      setLast({ text, status: 'copied' })
    } catch {
      // 권한이 없거나 https가 아니면 클립보드를 쓸 수 없다
      setLast({ text, status: 'failed' })
    }
  }

  return { status: last?.text === text ? last.status : 'idle', copy }
}
