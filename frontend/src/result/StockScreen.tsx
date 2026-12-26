import type { Profile, StockAnalysis } from '../api/types.ts'
import type { Screen } from '../routing/route.ts'
import { ChartPage } from './chart/ChartPage.tsx'
import { ContributionsPage } from './contributions/ContributionsPage.tsx'
import { MovePage } from './move/MovePage.tsx'
import { PricePage } from './price/PricePage.tsx'
import { ReportPage } from './report/ReportPage.tsx'

interface StockScreenProps {
  screen: Screen
  profile: Profile
  analysis: StockAnalysis
}

export function StockScreen({ screen, profile, analysis }: StockScreenProps) {
  switch (screen) {
    case 'price':
      return <PricePage profile={profile} analysis={analysis} />
    case 'chart':
      return <ChartPage analysis={analysis} />
    case 'contributions':
      return <ContributionsPage analysis={analysis} />
    case 'move':
      return <MovePage section={analysis.section} />
    case 'report':
      return <ReportPage profile={profile} analysis={analysis} />
  }
}
