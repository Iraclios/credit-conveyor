export interface PrescoringFormValues {
  amount: number;
  term: number;
  lastName: string;
  firstName: string;
  middleName: string;
  email: string;
  birthdate: string;
  passportSeries: string;
  passportNumber: string;
}

export type TextFieldName = Exclude<keyof PrescoringFormValues, 'amount' | 'term'>;

export interface TextField {
  kind: 'text';
  name: TextFieldName;
  label: string;
  placeholder: string;
  type?: 'text' | 'email';
  maxLength?: number;
  inputMode?: 'numeric';
  required?: string;
  pattern?: { value: RegExp; message: string };
  validate?: (value: string) => true | string;
  mask?: (value: string) => string;
}

export interface SelectField {
  kind: 'select';
  name: 'term';
  label: string;
  required: boolean;
  options: { value: number; label: string }[];
}

export type FormFieldConfig = TextField | SelectField;
