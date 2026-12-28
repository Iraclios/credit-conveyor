import type { ButtonHTMLAttributes } from 'react';
import './Button.scss';

export const Button = ({ className = '', ...rest }: ButtonHTMLAttributes<HTMLButtonElement>) => {
  return <button className={`button ${className}`.trim()} {...rest} />;
};
