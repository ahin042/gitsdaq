import { useSyncExternalStore } from 'react'
import { parseRoute, type Route } from './route.ts'
import { changeScreen, takeNext, transitionOf } from './transition.ts'
import './transition.css'

function subscribe(onChange: () => void) {
  function handle(event: HashChangeEvent) {
    const from = parseRoute(new URL(event.oldURL).hash)
    const to = new URL(event.newURL).hash
    changeScreen(transitionOf(from, parseRoute(to), takeNext() === to), onChange)
  }
  window.addEventListener('hashchange', handle)
  return () => window.removeEventListener('hashchange', handle)
}

export function useRoute(): Route {
  return parseRoute(useSyncExternalStore(subscribe, () => window.location.hash))
}
