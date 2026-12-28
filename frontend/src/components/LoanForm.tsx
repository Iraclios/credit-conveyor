import { useState } from 'react';
import type { ChangeEvent, CSSProperties, FormEvent } from 'react';
import { Button } from './Button';
import './LoanForm.scss';

const MIN = 15000;
const MAX = 600000;
const TERMS = ['6 month', '12 month', '18 month', '24 month'];

interface Field {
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

const formatDate = (raw: string) => {
  const d = raw.replace(/\D/g, '').slice(0, 8);
  return [d.slice(0, 2), d.slice(2, 4), d.slice(4)].filter(Boolean).join('-');
};

const isAdult = (value: string) => {
  const match = /^(\d{2})-(\d{2})-(\d{4})$/.exec(value);
  if (!match) return false;
  const [day, month, year] = match.slice(1).map(Number);
  const date = new Date(year, month - 1, day);
  const limit = new Date();
  limit.setFullYear(limit.getFullYear() - 18);
  const isReal = date.getDate() === day && date.getMonth() === month - 1;
  return isReal && year >= 1900 && date <= limit;
};

const FIELDS: Field[] = [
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

const format = (n: number) => new Intl.NumberFormat('ru-RU').format(n);

export function LoanForm() {
  const [amount, setAmount] = useState(150000);
  const [values, setValues] = useState<Record<string, string>>({ term: TERMS[0] });
  const [touched, setTouched] = useState<Record<string, boolean>>({});

  const errorOf = (field: Field) =>
    touched[field.id] && field.validate ? field.validate(values[field.id] ?? '') : '';

  function handleChange(field: Field, e: ChangeEvent<HTMLInputElement | HTMLSelectElement>) {
    let value = e.target.value;
    if (field.numeric) value = value.replace(/\D/g, '');
    if (field.mask === 'date') value = formatDate(value);
    setValues((prev) => ({ ...prev, [field.id]: value }));
  }

  function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setTouched(Object.fromEntries(FIELDS.map((f) => [f.id, true])));
  }

  return (
    <section className="loan-form">
      <form onSubmit={handleSubmit} noValidate>
        <div className="loan-form__top">
          <div className="loan-form__left">
            <div className="loan-form__head">
              <h2 className="loan-form__title">Customize your card</h2>
              <span className="loan-form__step">Step 1 of 5</span>
            </div>
            <div className="loan-form__slider">
              <label htmlFor="amount" className="loan-form__slider-label">
                Select amount
              </label>
              <output className="loan-form__slider-value">{format(amount)}</output>
              <input
                id="amount"
                className="loan-form__range"
                type="range"
                min={MIN}
                max={MAX}
                step={1000}
                value={amount}
                onChange={(e) => setAmount(Number(e.target.value))}
                style={
                  { '--progress': `${((amount - MIN) / (MAX - MIN)) * 100}%` } as CSSProperties
                }
              />
              <div className="loan-form__slider-range">
                <span>{format(MIN)}</span>
                <span>{format(MAX)}</span>
              </div>
            </div>
          </div>
          <div className="loan-form__summary">
            <h3 className="loan-form__summary-title">You have chosen the amount</h3>
            <p className="loan-form__summary-value">{format(amount)} ₽</p>
          </div>
        </div>

        <fieldset className="loan-form__contacts">
          <legend className="loan-form__subtitle">Contact Information</legend>
          <div className="loan-form__grid">
            {FIELDS.map((field) => {
              const error = errorOf(field);
              const {
                id,
                label,
                placeholder,
                type = 'text',
                required,
                maxLength,
                numeric,
                mask,
              } = field;
              const isValid = Boolean(field.validate && touched[id] && !error);
              const commonProps = {
                id,
                value: values[id] ?? '',
                onChange: (e: ChangeEvent<HTMLInputElement | HTMLSelectElement>) =>
                  handleChange(field, e),
                onBlur: () => setTouched((prev) => ({ ...prev, [id]: true })),
                'aria-required': required,
                'aria-invalid': Boolean(error),
                'aria-describedby': error ? `${id}-error` : undefined,
              };
              return (
                <div key={id} className="loan-form__field">
                  <label htmlFor={id} className="loan-form__label">
                    {label}
                    {required && <span className="loan-form__required"> *</span>}
                  </label>
                  {id === 'term' ? (
                    <select {...commonProps} className="loan-form__input loan-form__input--select">
                      {TERMS.map((t) => (
                        <option key={t}>{t}</option>
                      ))}
                    </select>
                  ) : (
                    <input
                      {...commonProps}
                      className={`loan-form__input${error ? ' loan-form__input--error' : ''}${isValid ? ' loan-form__input--success' : ''}`}
                      type={type}
                      placeholder={placeholder}
                      maxLength={maxLength}
                      inputMode={numeric || mask ? 'numeric' : undefined}
                    />
                  )}
                  {error && (
                    <p id={`${id}-error`} className="loan-form__error">
                      {error}
                    </p>
                  )}
                </div>
              );
            })}
          </div>
        </fieldset>

        <Button type="submit" className="loan-form__submit">
          Continue
        </Button>
      </form>
    </section>
  );
}
