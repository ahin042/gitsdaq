import { priceScale } from './scale.ts'

interface PriceLineProps {
  className?: string
  prices: number[]
}

const SIZE = 100
const TOP = 5
const BOTTOM = 75

// 화면 폭에 맞춰 늘어나는 주가선으로, 선 아래를 한 톤 진한 색으로 채운다
export function PriceLine({ className, prices }: PriceLineProps) {
  const scaleY = priceScale(Math.min(...prices), Math.max(...prices), BOTTOM - TOP)
  // 하루치만 있어도 선이 보이도록 양 끝을 잇는다
  const values = prices.length === 1 ? [prices[0], prices[0]] : prices
  const line = values
    .map((price, index) => {
      const x = (index / (values.length - 1)) * SIZE
      return `${x.toFixed(3)} ${(TOP + scaleY(price)).toFixed(3)}`
    })
    .join('L')

  return (
    <svg className={className} viewBox={`0 0 ${SIZE} ${SIZE}`} preserveAspectRatio="none" aria-hidden="true">
      <path className="price-line-area" d={`M${line}V${SIZE}H0Z`} fill="var(--theme-area)" />
      <path
        className="price-line-stroke"
        d={`M${line}`}
        fill="none"
        stroke="currentcolor"
        strokeWidth={3}
        strokeLinejoin="round"
        vectorEffect="non-scaling-stroke"
      />
    </svg>
  )
}
