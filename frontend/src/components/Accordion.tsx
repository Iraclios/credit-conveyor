import { useId, useState } from 'react';
import type { ReactNode } from 'react';
import chevron from '../assets/icons/expand-down.svg';
import './Accordion.scss';

interface AccordionItem {
  title: string;
  content: ReactNode;
}

interface AccordionProps {
  items: AccordionItem[];
  allowMultiple?: boolean;
  defaultOpen?: number[];
}

export const Accordion = ({ items, allowMultiple = false, defaultOpen = [] }: AccordionProps) => {
  const [openIndexes, setOpenIndexes] = useState<number[]>(
    allowMultiple ? defaultOpen : defaultOpen.slice(0, 1),
  );
  const baseId = useId();

  const toggle = (index: number) => {
    setOpenIndexes((prev) => {
      if (prev.includes(index)) return prev.filter((i) => i !== index);
      return allowMultiple ? [...prev, index] : [index];
    });
  };

  return (
    <div className="accordion">
      {items.map(({ title, content }, index) => {
        const open = openIndexes.includes(index);
        const triggerId = `${baseId}-trigger-${index}`;
        const panelId = `${baseId}-panel-${index}`;

        return (
          <div key={title} className="accordion__item">
            <h3 className="accordion__heading">
              <button
                id={triggerId}
                type="button"
                className="accordion__trigger"
                aria-expanded={open}
                aria-controls={panelId}
                onClick={() => toggle(index)}
              >
                <span>{title}</span>
                <img
                  className={`accordion__icon${open ? ' accordion__icon--open' : ''}`}
                  src={chevron}
                  alt=""
                  width={24}
                  height={24}
                />
              </button>
            </h3>
            <div
              id={panelId}
              role="region"
              aria-labelledby={triggerId}
              className="accordion__panel"
              hidden={!open}
            >
              <div className="accordion__answer">{content}</div>
            </div>
          </div>
        );
      })}
    </div>
  );
};
