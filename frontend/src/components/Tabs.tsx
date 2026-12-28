import { TABS } from '../constants/tabs';
import type { TabId } from '../types/tabs';
import './Tabs.scss';

interface TabsProps {
  active: TabId;
  onChange: (id: TabId) => void;
}

export const Tabs = ({ active, onChange }: TabsProps) => {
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
};
