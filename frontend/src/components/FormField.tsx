import type { ReactNode } from 'react';
import { Label } from './Label';
import './FormField.scss';

interface FormFieldProps {
  id: string;
  label: string;
  required?: boolean;
  error?: string;
  children: ReactNode;
}

export const FormField = ({ id, label, required, error, children }: FormFieldProps) => (
  <div className="form-field">
    <Label htmlFor={id} required={required}>
      {label}
    </Label>
    {children}
    {error && (
      <p id={`${id}-error`} className="form-field__error" role="alert">
        {error}
      </p>
    )}
  </div>
);
