import type { CardColor } from './cardCode.ts'
import './CardColorPicker.css'

const COLORS: { value: CardColor; label: string }[] = [
  { value: 'light', label: '화이트' },
  { value: 'dark', label: '블랙' },
]

interface CardColorPickerProps {
  value: CardColor
  onChange: (color: CardColor) => void
}

export function CardColorPicker({ value, onChange }: CardColorPickerProps) {
  return (
    <fieldset className="card-colors">
      <legend>카드 색</legend>
      {COLORS.map((color) => (
        <label key={color.value}>
          <input
            type="radio"
            name="card-color"
            checked={color.value === value}
            onChange={() => onChange(color.value)}
          />
          {color.label}
        </label>
      ))}
    </fieldset>
  )
}
