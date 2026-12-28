import './Tabs.scss';

export type TabId = 'about' | 'rates' | 'cashback' | 'faq';

export const TABS: { id: TabId; label: string }[] = [
  { id: 'about', label: 'About card' },
  { id: 'rates', label: 'Rates and conditions' },
  { id: 'cashback', label: 'Cashback' },
  { id: 'faq', label: 'FAQ' },
];

interface TabsProps {
  active: TabId;
  onChange: (id: TabId) => void;
}

export function Tabs({ active, onChange }: TabsProps) {
  return (
    <div className="tabs" role="tablist" aria-label="Card sections">
      {TABS.map(({ id, label }) => (
        <button
          key={id}
          id={`tab-${id}`}
          type="button"
          role="tab"
          aria-selected={id === active}
          aria-controls="tab-panel"
          className={`tabs__item${id === active ? ' tabs__item--active' : ''}`}
          onClick={() => onChange(id)}
        >
          {label}
        </button>
      ))}
    </div>
  );
}
