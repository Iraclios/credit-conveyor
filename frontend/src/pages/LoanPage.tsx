import { Cashback } from '../components/Cashback';
import { Faq } from '../components/Faq';
import { Features } from '../components/Features';
import { Hero } from '../components/Hero';
import { LoanForm } from '../components/LoanForm';
import { RatesTable } from '../components/RatesTable';
import { Steps } from '../components/Steps';
import { Tabs } from '../components/Tabs';
import { TABS } from '../constants/tabs';
import type { TabId } from '../types/tabs';

const TAB_CONTENT: Record<TabId, JSX.Element> = {
  about: <Features />,
  rates: <RatesTable />,
  cashback: <Cashback />,
  faq: <Faq />,
};

const TAB_ITEMS = TABS.map((tab) => ({ ...tab, content: TAB_CONTENT[tab.id] }));

export const LoanPage = () => (
  <main className="container">
    <Hero />
    <Tabs items={TAB_ITEMS} ariaLabel="Card sections" />
    <Steps />
    <LoanForm />
  </main>
);
