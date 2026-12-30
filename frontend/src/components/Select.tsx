import { forwardRef } from 'react';
import type { SelectHTMLAttributes } from 'react';
import './Input.scss';

interface SelectProps extends SelectHTMLAttributes<HTMLSelectElement> {
  options: { value: string | number; label: string }[];
}

export const Select = forwardRef<HTMLSelectElement, SelectProps>(
  ({ options, className = '', ...rest }, ref) => (
    <select ref={ref} className={`input input--select ${className}`.trim()} {...rest}>
      {options.map(({ value, label }) => (
        <option key={value} value={value}>
          {label}
        </option>
      ))}
    </select>
  ),
);

Select.displayName = 'Select';
