import type { MoveSection, MoveType } from '../../api/types.ts'
import { SectionCandles } from '../../chart/SectionCandles.tsx'
import { fitStyle } from '../../text/fit.ts'
import { monthDay, signedPercent, won } from '../../text/format.ts'
import { RisingText } from '../../text/RisingText.tsx'
import './MovePage.css'

const TITLES: Record<MoveType, string> = {
  SURGE: '커밋이 쏟아지자\n주가도 치솟았습니다',
  PLUNGE: '커밋이 줄어들자\n주가도 무너졌습니다',
  SWING: '가장 크게 흔들린 5주도\n이 정도였습니다',
}

const NO_MOVE_TITLE = '이제 막 상장해\n아직 움직임이 없습니다'

export function MovePage({ section }: { section: MoveSection }) {
  const rate = signedPercent(section.changeRate)
  return (
    <main className="move">
      <div>
        <h1>{section.startPrice === section.endPrice ? NO_MOVE_TITLE : TITLES[section.type]}</h1>
        <p className="move-rate">
          <strong style={fitStyle(rate)}>
            <RisingText text={rate} durationMs={600} />
          </strong>
        </p>
        <p className="move-period">
          {monthDay(section.from)} {won(section.startPrice)}에서
          <br />
          {monthDay(section.to)} {won(section.endPrice)}까지
        </p>
      </div>
      <SectionCandles className="move-candles" section={section} />
    </main>
  )
}
