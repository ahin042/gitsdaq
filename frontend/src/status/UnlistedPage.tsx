import { HOME_PATH } from '../routing/route.ts'
import { StatusPage } from './StatusPage.tsx'

export function UnlistedPage({ login }: { login: string }) {
  return (
    <StatusPage
      title="아직 상장 전입니다"
      description={`@${login}에게 공개된 기여가 없습니다. 첫 커밋을 올리면 그날 10,000원으로 상장합니다.`}
    >
      <a href={HOME_PATH}>다른 아이디 입력하기</a>
    </StatusPage>
  )
}
