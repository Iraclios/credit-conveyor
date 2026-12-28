import type { ButtonHTMLAttributes } from 'react';
import { Loader } from './Loader';
import './Button.scss';

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  loading?: boolean;
}

export const Button = ({
  loading = false,
  disabled,
  className = '',
  children,
  ...rest
}: ButtonProps) => (
  <button
    className={`button${loading ? ' button--loading' : ''} ${className}`.trim()}
    disabled={disabled || loading}
    aria-busy={loading || undefined}
    {...rest}
  >
    <span className="button__content">{children}</span>
    {loading && <Loader size={20} label="Sending" className="button__loader" />}
  </button>
);
