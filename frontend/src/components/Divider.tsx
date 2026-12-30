import type { CSSProperties } from 'react';
import './Divider.scss';

interface DividerProps {
  orientation?: 'horizontal' | 'vertical';
  variant?: 'solid' | 'dashed';
  color?: string;
  thickness?: number;
  className?: string;
}

export const Divider = ({
  orientation = 'horizontal',
  variant = 'solid',
  color,
  thickness,
  className = '',
}: DividerProps) => {
  const style = {
    ...(color && { '--divider-color': color }),
    ...(thickness && { '--divider-thickness': `${thickness}px` }),
  } as CSSProperties;

  return (
    <div
      role="separator"
      aria-orientation={orientation}
      className={`divider divider--${orientation} divider--${variant} ${className}`.trim()}
      style={style}
    />
  );
};
