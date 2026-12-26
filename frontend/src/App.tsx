import { HomePage } from './home/HomePage.tsx'
import { ResultPage } from './result/ResultPage.tsx'
import { useRoute } from './routing/useRoute.ts'

function App() {
  const route = useRoute()
  if (route.name === 'home') {
    return <HomePage />
  }
  return <ResultPage key={route.login} login={route.login} screen={route.screen} />
}

export default App
