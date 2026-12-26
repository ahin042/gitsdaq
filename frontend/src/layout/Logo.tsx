import { HOME_PATH } from '../routing/route.ts'
import './Logo.css'

export function Logo() {
  return (
    <header className="logo">
      <a href={HOME_PATH}>Gitsdaq</a>
    </header>
  )
}
