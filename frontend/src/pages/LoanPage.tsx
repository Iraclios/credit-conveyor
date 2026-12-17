import { useState } from 'react';
import { Hero } from '../components/Hero';
import { Tabs } from '../components/Tabs';
import type { TabId } from '../components/Tabs';
import { Features } from '../components/Features';
import { RatesTable } from '../components/RatesTable';
import { Cashback } from '../components/Cashback';
import { Faq } from '../components/Faq';
import { Steps } from '../components/Steps';
import { LoanForm } from '../components/LoanForm';

export function LoanPage() {
  const [tab, setTab] = useState<TabId>('about');

  return (
    <main className="container">
      <Hero />
      <Tabs active={tab} onChange={setTab} />
      <div id="tab-panel" role="tabpanel" aria-labelledby={`tab-${tab}`}>
        {tab === 'about' && <Features />}
        {tab === 'rates' && <RatesTable />}
        {tab === 'cashback' && <Cashback />}
        {tab === 'faq' && <Faq />}
      </div>
      <Steps />
      <LoanForm />
    </main>
  );
}
