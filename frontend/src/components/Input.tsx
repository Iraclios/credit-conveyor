import { forwardRef } from 'react';
import type { InputHTMLAttributes } from 'react';
import './Input.scss';

interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
  error?: boolean;
  success?: boolean;
  plain?: boolean;
}

export const Input = forwardRef<HTMLInputElement, InputProps>(
  ({ error, success, plain, className = '', ...rest }, ref) => {
    const modifiers = [
      error && 'input--error',
      success && 'input--success',
      plain && 'input--plain',
    ]
      .filter(Boolean)
      .join(' ');

    return (
      <input
        ref={ref}
        className={`input ${modifiers} ${className}`.trim()}
        aria-invalid={error || undefined}
        aria-describedby={error ? `${rest.id}-error` : undefined}
        {...rest}
      />
    );
  },
);

Input.displayName = 'Input';
