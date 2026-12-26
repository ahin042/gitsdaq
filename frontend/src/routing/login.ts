const LOGIN_FORMAT = /^[A-Za-z0-9][A-Za-z0-9-]{0,38}$/

// 앞의 @와 공백은 지우고, GitHub 아이디 형식이 아니면 null을 돌려준다
export function normalizeLogin(input: string): string | null {
  const login = input.trim().replace(/^@/, '')
  return LOGIN_FORMAT.test(login) ? login : null
}
