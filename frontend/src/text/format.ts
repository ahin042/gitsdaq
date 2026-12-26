export function won(price: number): string {
  return `${count(price)}원`
}

export function count(value: number): string {
  return Math.round(value).toLocaleString('ko-KR')
}

// 0.1을 10.0%로 쓴다
export function percent(rate: number): string {
  return `${Math.abs(rate * 100).toLocaleString('ko-KR', { minimumFractionDigits: 1, maximumFractionDigits: 1 })}%`
}

export function signedPercent(rate: number): string {
  const text = percent(rate)
  if (text === '0.0%') {
    return text
  }
  return (rate > 0 ? '+' : '-') + text
}

export function monthOf(date: string): number {
  return Number(date.slice(5, 7))
}

export function monthDay(date: string): string {
  return `${monthOf(date)}월 ${Number(date.slice(8, 10))}일`
}
