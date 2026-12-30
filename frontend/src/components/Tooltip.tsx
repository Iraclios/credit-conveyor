import { useId, useState } from 'react';
import type { KeyboardEvent, ReactNode } from 'react';
import './Tooltip.scss';

interface TooltipProps {
  content: ReactNode;
  children: ReactNode;
  className?: string;
}

export const Tooltip = ({ content, children, className = '' }: TooltipProps) => {
  const id = useId();
  const [dismissed, setDismissed] = useState(false);

  const handleKeyDown = (e: KeyboardEvent) => {
    if (e.key === 'Escape') setDismissed(true);
  };

  return (
    <div
      className={`tooltip${dismissed ? ' tooltip--dismissed' : ''} ${className}`.trim()}
      tabIndex={0}
      aria-describedby={id}
      onKeyDown={handleKeyDown}
      onMouseLeave={() => setDismissed(false)}
      onBlur={() => setDismissed(false)}
    >
      {children}
      <span id={id} role="tooltip" className="tooltip__bubble">
        {content}
      </span>
    </div>
  );
};
