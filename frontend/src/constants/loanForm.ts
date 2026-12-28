import type { Field } from '../types/form';
import { isAdult } from '../utils/date';

export const AMOUNT_MIN = 15000;
export const AMOUNT_MAX = 600000;
export const AMOUNT_STEP = 1000;
export const AMOUNT_DEFAULT = 150000;

export const TERMS = ['6 month', '12 month', '18 month', '24 month'];

export const LOAN_FORM_FIELDS: Field[] = [
  {
    id: 'lastName',
    label: 'Your last name',
    placeholder: 'For Example Doe',
    required: true,
    validate: (v) => (v.trim() ? '' : 'Enter your last name'),
  },
  {
    id: 'firstName',
    label: 'Your first name',
    placeholder: 'For Example Jhon',
    required: true,
    validate: (v) => (v.trim() ? '' : 'Enter your first name'),
  },
  { id: 'patronymic', label: 'Your patronymic', placeholder: 'For Example Victorovich' },
  { id: 'term', label: 'Select term', required: true },
  {
    id: 'email',
    label: 'Your email',
    placeholder: 'test@gmail.com',
    type: 'email',
    required: true,
    validate: (v) => (/^\S+@\S+\.\S+$/.test(v) ? '' : 'Incorrect email address'),
  },
  {
    id: 'birthDate',
    label: 'Your date of birth',
    placeholder: 'Select Date and Time',
    maxLength: 10,
    mask: 'date',
    required: true,
    validate: (v) => (isAdult(v) ? '' : 'Incorrect date of birth'),
  },
  {
    id: 'passportSeries',
    label: 'Your passport series',
    placeholder: '0000',
    required: true,
    maxLength: 4,
    numeric: true,
    validate: (v) => (/^\d{4}$/.test(v) ? '' : 'The series must be 4 digits'),
  },
  {
    id: 'passportNumber',
    label: 'Your passport number',
    placeholder: '000000',
    required: true,
    maxLength: 6,
    numeric: true,
    validate: (v) => (/^\d{6}$/.test(v) ? '' : 'The series must be 6 digits'),
  },
];
