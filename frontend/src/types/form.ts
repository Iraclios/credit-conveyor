export interface Field {
  id: string;
  label: string;
  placeholder?: string;
  type?: string;
  required?: boolean;
  maxLength?: number;
  numeric?: boolean;
  mask?: 'date';
  validate?: (value: string) => string;
}
