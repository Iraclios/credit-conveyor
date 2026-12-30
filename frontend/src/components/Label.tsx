import type { LabelHTMLAttributes } from 'react';
import './Label.scss';

interface LabelProps extends LabelHTMLAttributes<HTMLLabelElement> {
  required?: boolean;
}

export const Label = ({ required, children, className = '', ...rest }: LabelProps) => (
  <label className={`label ${className}`.trim()} {...rest}>
    {children}
    {required && <span className="label__required"> *</span>}
  </label>
);
