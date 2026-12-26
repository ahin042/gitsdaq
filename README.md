# Gitsdaq (깃스닥)

**내 깃허브가 주식이라면**

GitHub 아이디를 입력하면 최근 1년 활동을 분석해 주식처럼 보여주는 웹사이트입니다.

**[gitsdaq.vercel.app](https://gitsdaq.vercel.app)에서 내 주가 보기**

> 주가와 투자의견은 GitHub 공개 활동으로 만든 가상의 값이며, 실제 투자와 관계없습니다.

![첫 화면](docs/images/home.png)

## 이용 흐름

1. GitHub 아이디를 입력합니다. 로그인은 필요 없습니다.
2. 활동으로 계산한 현재가와 1년 차트를 봅니다.
3. 기여 내역과 가장 크게 움직인 구간을 확인합니다.
4. 투자의견이 담긴 리포트를 봅니다.
5. 내 GitHub README에 붙일 카드 코드를 복사합니다.

## 화면

| 현재가 | 1년 차트 |
| --- | --- |
| ![현재가 화면](docs/images/price.png) | ![1년 차트 화면](docs/images/chart.png) |
| **기여 내역** | **급등 구간** |
| ![기여 내역 화면](docs/images/contributions.png) | ![급등 구간 화면](docs/images/move.png) |

![리포트 화면](docs/images/report.png)

## README 카드

리포트 화면에서 복사한 코드를 README에 붙이면 이런 카드가 보입니다. 화이트와 블랙 가운데 고를 수 있고, 주가가 바뀌면 카드도 따라 바뀝니다.

[![Gitsdaq 카드](https://gitsdaq.vercel.app/card/ahin042?theme=light)](https://gitsdaq.vercel.app/#/ahin042/price)

```md
![Gitsdaq](https://gitsdaq.vercel.app/card/내아이디?theme=light)
```

## 주가가 정해지는 방식

- GitHub 프로필의 기여 달력과 같은 기간(이번 주를 포함한 53주)을 사용합니다.
- 그 기간의 첫날을 10,000원으로 시작합니다. 첫 기여가 그 안에 있으면 그날이 상장일입니다.
- 평소보다 많이 기여한 날은 오르고, 적게 기여한 날은 내립니다. 평소 기준은 직전 최대 120일의 하루 평균 기여입니다.
- 기여 없는 날이 3일 이상 이어지면 더 크게 내립니다.

## 투자의견

위에서부터 먼저 맞는 것으로 정합니다.

| 의견 | 기준 |
| --- | --- |
| 거래정지 | 30일 이상 기여 없음 |
| 신규 상장 | 첫 기여 후 60일 이내 |
| 강력 매수 | 수익률 +150% 이상 |
| 매수 | 수익률 +20% 이상 |
| 보유 | 수익률 -20% 초과, +20% 미만 |
| 매도 | 수익률 -20% 이하 |

## GitHub API 사용

### 사용 목적

입력한 아이디의 1년 기여 기록을 가져와 가상 주가, 차트, 리포트, README 카드를 만드는 데만 사용합니다.

### 가져오는 데이터

GitHub GraphQL API의 `user.contributionsCollection`을 서버에서 호출합니다.

날짜별 기여 수는 프로필과 같은 숫자를 보여주려고 공개된 프로필의 기여 달력에서도 읽습니다. API는 일부 활동을 빼고 세어 프로필보다 적을 때가 있기 때문입니다. 달력을 읽지 못하면 API 값을 그대로 사용합니다.

| 데이터 | 쓰는 곳 |
| --- | --- |
| 날짜별 기여 수 | 주가, 차트, 거래량, 연속 기여 |
| 커밋, PR, 리뷰, 이슈, 저장소 생성 수 | 기여 내역 |
| 비공개 기여 수 (프로필에 공개한 경우, 횟수만) | 기여 내역 |
| 아이디, 이름, 프로필 사진 | 결과 화면과 README 카드 |

### 데이터를 다루는 원칙

- GitHub 프로필에 공개된 활동만 사용하고, 사용자에게 로그인이나 권한을 요구하지 않습니다.
- 코드 내용과 이메일은 가져오지 않습니다.
- GitHub에 글을 쓰거나 설정을 바꾸지 않고 읽기만 합니다.
- 데이터베이스에 저장하지 않습니다. 같은 요청을 반복하지 않도록 서버에 최대 1시간, 배포한 곳의 캐시에 최대 7일 동안만 둡니다.
- API 토큰은 서버의 환경 변수 `GITHUB_TOKEN`으로만 읽고, 브라우저로 보내지 않습니다.

## 폴더 구조

| 폴더 | 내용 |
| --- | --- |
| `backend/` | GitHub 활동 조회와 주가 계산 API (Java, Spring Boot) |
| `frontend/` | 결과 화면 (React, TypeScript, Vite) |

## 직접 실행하기

Java 21과 Node.js가 필요합니다.

1. [GitHub 토큰](https://github.com/settings/tokens)을 만듭니다. 공개 정보만 읽으므로 권한은 고르지 않아도 됩니다.
2. `.env.example`을 `.env`로 복사하고 `GITHUB_TOKEN`에 토큰을 넣습니다.
3. 서버를 켭니다.

   ```bash
   set -a && source .env && set +a && ./backend/gradlew -p backend bootRun
   ```

4. 다른 터미널에서 화면을 켜고 http://localhost:5173 을 엽니다.

   ```bash
   npm --prefix frontend ci && npm --prefix frontend run dev
   ```

테스트는 이렇게 실행합니다.

```bash
./backend/gradlew -p backend test && npm --prefix frontend test
```

## 배포하기

Vercel에 저장소를 연결하면 [vercel.json](vercel.json)에 적은 대로 배포됩니다. 프로젝트의 환경 변수에 `GITHUB_TOKEN`을 넣어야 합니다.

- 화면은 `frontend/`를 빌드해 보여줍니다.
- `/api`와 `/card`는 [backend/Dockerfile](backend/Dockerfile)로 만든 서버가 응답합니다.
