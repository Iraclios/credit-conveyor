import type { FormFieldConfig, PrescoringFormValues } from '../types/form';
import { formatDate } from '../utils/date';
import { onlyDigits } from '../utils/format';
import { EMAIL, FOUR_DIGITS, LATIN_NAME, SIX_DIGITS, validateBirthdate } from '../utils/validators';

export const AMOUNT_MIN = 150000;
export const AMOUNT_MAX = 600000;
export const AMOUNT_STEP = 1000;

export const TERM_OPTIONS = [6, 12, 18, 24].map((value) => ({ value, label: `${value} month` }));

export const PRESCORING_DEFAULTS: PrescoringFormValues = {
  amount: 150000,
  term: 6,
  lastName: '',
  firstName: '',
  middleName: '',
  email: '',
  birthdate: '',
  passportSeries: '',
  passportNumber: '',
};

const LATIN_ONLY = { value: LATIN_NAME, message: 'Use latin letters only' };

export const PRESCORING_FIELDS: FormFieldConfig[] = [
  {
    kind: 'text',
    name: 'lastName',
    label: 'Your last name',
    placeholder: 'For Example Doe',
    required: 'Enter your last name',
    pattern: LATIN_ONLY,
  },
  {
    kind: 'text',
    name: 'firstName',
    label: 'Your first name',
    placeholder: 'For Example Jhon',
    required: 'Enter your first name',
    pattern: LATIN_ONLY,
  },
  {
    kind: 'text',
    name: 'middleName',
    label: 'Your patronymic',
    placeholder: 'For Example Victorovich',
    pattern: LATIN_ONLY,
  },
  { kind: 'select', name: 'term', label: 'Select term', required: true, options: TERM_OPTIONS },
  {
    kind: 'text',
    name: 'email',
    label: 'Your email',
    placeholder: 'test@gmail.com',
    type: 'email',
    required: 'Incorrect email address',
    pattern: { value: EMAIL, message: 'Incorrect email address' },
  },
  {
    kind: 'text',
    name: 'birthdate',
    label: 'Your date of birth',
    placeholder: 'Select Date and Time',
    maxLength: 10,
    inputMode: 'numeric',
    required: 'Incorrect date of birth',
    validate: validateBirthdate,
    mask: formatDate,
  },
  {
    kind: 'text',
    name: 'passportSeries',
    label: 'Your passport series',
    placeholder: '0000',
    maxLength: 4,
    inputMode: 'numeric',
    required: 'The series must be 4 digits',
    pattern: { value: FOUR_DIGITS, message: 'The series must be 4 digits' },
    mask: onlyDigits,
  },
  {
    kind: 'text',
    name: 'passportNumber',
    label: 'Your passport number',
    placeholder: '000000',
    maxLength: 6,
    inputMode: 'numeric',
    required: 'The series must be 6 digits',
    pattern: { value: SIX_DIGITS, message: 'The series must be 6 digits' },
    mask: onlyDigits,
  },
];

export const LOAN_FORM_ID = 'loan-form';
export const SUBMIT_DELAY_MS = 1500;
