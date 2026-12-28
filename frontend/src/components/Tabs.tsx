import { useId, useState } from 'react';
import type { TabItem } from '../types/tabs';
import './Tabs.scss';

interface TabsProps {
  items: TabItem[];
  defaultActiveId?: string;
  ariaLabel?: string;
}

export const Tabs = ({ items, defaultActiveId, ariaLabel }: TabsProps) => {
  const [activeId, setActiveId] = useState(defaultActiveId ?? items[0].id);
  const baseId = useId();
  const activeItem = items.find((item) => item.id === activeId);

  return (
      <div className="tabs">
        <div className="tabs__list" role="tablist" aria-label={ariaLabel}>
          {items.map(({ id, label }) => (
              <button
                  key={id}
                  id={`${baseId}-tab-${id}`}
                  type="button"
                  role="tab"
                  aria-selected={id === activeId}
                  aria-controls={`${baseId}-panel`}
                  className={`tabs__item${id === activeId ? ' tabs__item--active' : ''}`}
                  onClick={() => setActiveId(id)}
              >
                {label}
              </button>
          ))}
        </div>
        <div
            id={`${baseId}-panel`}
            role="tabpanel"
            aria-labelledby={`${baseId}-tab-${activeId}`}
            className="tabs__panel"
        >
          {activeItem?.content}
        </div>
      </div>
  );
};