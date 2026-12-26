import type { StockErrorCode } from '../api/client.ts'
import { HOME_PATH } from '../routing/route.ts'
import { StatusPage } from './StatusPage.tsx'

interface ErrorPageProps {
  login: string
  code: StockErrorCode
  retrying: boolean
  onRetry: () => void
}

export function ErrorPage({ login, code, retrying, onRetry }: ErrorPageProps) {
  const { title, description, canRetry } = messageOf(login, code)
  return (
    <StatusPage title={title} description={description}>
      {canRetry && (
        <button type="button" onClick={onRetry} disabled={retrying}>
          {retrying ? '다시 시도 중' : '다시 시도'}
        </button>
      )}
      <a href={HOME_PATH}>다른 아이디 입력하기</a>
    </StatusPage>
  )
}

function messageOf(login: string, code: StockErrorCode) {
  switch (code) {
    case 'INVALID_LOGIN':
      return {
        title: '아이디를 확인해 주세요',
        description: 'GitHub 아이디는 영문, 숫자, 하이픈(-)만 쓸 수 있습니다.',
        canRetry: false,
      }
    case 'USER_NOT_FOUND':
      return {
        title: '없는 종목입니다',
        description: `GitHub에서 @${login} 사용자를 찾을 수 없습니다.`,
        canRetry: false,
      }
    case 'RATE_LIMITED':
      return {
        title: '지금 조회가 많습니다',
        description: 'GitHub 조회 한도를 넘었습니다. 잠시 후 다시 시도해 주세요.',
        canRetry: true,
      }
    case 'NOT_AUTHORIZED':
    case 'UNAVAILABLE':
      return {
        title: '지금은 조회할 수 없습니다',
        description: '활동 기록을 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.',
        canRetry: true,
      }
  }
}
