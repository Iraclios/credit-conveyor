import type { CSSProperties, InputHTMLAttributes } from 'react';
import './Slider.scss';

interface SliderProps extends Omit<
  InputHTMLAttributes<HTMLInputElement>,
  'type' | 'value' | 'onChange'
> {
  value: number;
  min: number;
  max: number;
  onValueChange: (value: number) => void;
}

export const Slider = ({
  value,
  min,
  max,
  onValueChange,
  className = '',
  ...rest
}: SliderProps) => {
  const progress = ((value - min) / (max - min)) * 100;

  return (
    <input
      type="range"
      className={`slider ${className}`.trim()}
      min={min}
      max={max}
      value={value}
      onChange={(e) => onValueChange(Number(e.target.value))}
      style={{ '--progress': `${progress}%` } as CSSProperties}
      {...rest}
    />
  );
};
