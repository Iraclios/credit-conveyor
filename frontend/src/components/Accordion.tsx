import { useId, useState } from 'react';
import type { ReactNode } from 'react';
import chevron from '../assets/icons/expand-down.svg';
import './Accordion.scss';

interface AccordionProps {
  question: string;
  children: ReactNode;
  defaultOpen?: boolean;
}

export const Accordion = ({ question, children, defaultOpen = true }: AccordionProps) => {
  const [open, setOpen] = useState(defaultOpen);
  const panelId = useId();

  return (
    <div className="accordion">
      <h3 className="accordion__heading">
        <button
          type="button"
          className="accordion__trigger"
          aria-expanded={open}
          aria-controls={panelId}
          onClick={() => setOpen(!open)}
        >
          <span>{question}</span>
          <img
            className={`accordion__icon${open ? ' accordion__icon--open' : ''}`}
            src={chevron}
            alt=""
            width={24}
            height={24}
          />
        </button>
      </h3>
      <div id={panelId} className="accordion__panel" hidden={!open}>
        <p className="accordion__answer">{children}</p>
      </div>
    </div>
  );
};
