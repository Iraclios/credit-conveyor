import { useState } from 'react';
import type { ChangeEvent, CSSProperties, FormEvent } from 'react';
import { Button } from './Button';
import {
  AMOUNT_DEFAULT,
  AMOUNT_MAX,
  AMOUNT_MIN,
  AMOUNT_STEP,
  LOAN_FORM_FIELDS,
  TERMS,
} from '../constants/loanForm';
import type { Field } from '../types/form';
import { formatDate } from '../utils/date';
import { formatNumber } from '../utils/format';
import './LoanForm.scss';

export const LoanForm = () => {
  const [amount, setAmount] = useState(AMOUNT_DEFAULT);
  const [values, setValues] = useState<Record<string, string>>({ term: TERMS[0] });
  const [touched, setTouched] = useState<Record<string, boolean>>({});

  const errorOf = (field: Field) =>
    touched[field.id] && field.validate ? field.validate(values[field.id] ?? '') : '';

  const handleChange = (field: Field, e: ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
    let value = e.target.value;
    if (field.numeric) value = value.replace(/\D/g, '');
    if (field.mask === 'date') value = formatDate(value);
    setValues((prev) => ({ ...prev, [field.id]: value }));
  };

  const handleSubmit = (event: FormEvent) => {
    event.preventDefault();
    setTouched(Object.fromEntries(LOAN_FORM_FIELDS.map((f) => [f.id, true])));
  };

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
              <output className="loan-form__slider-value">{formatNumber(amount)}</output>
              <input
                id="amount"
                className="loan-form__range"
                type="range"
                min={AMOUNT_MIN}
                max={AMOUNT_MAX}
                step={AMOUNT_STEP}
                value={amount}
                onChange={(e) => setAmount(Number(e.target.value))}
                style={
                  {
                    '--progress': `${((amount - AMOUNT_MIN) / (AMOUNT_MAX - AMOUNT_MIN)) * 100}%`,
                  } as CSSProperties
                }
              />
              <div className="loan-form__slider-range">
                <span>{formatNumber(AMOUNT_MIN)}</span>
                <span>{formatNumber(AMOUNT_MAX)}</span>
              </div>
            </div>
          </div>
          <div className="loan-form__summary">
            <h3 className="loan-form__summary-title">You have chosen the amount</h3>
            <p className="loan-form__summary-value">{formatNumber(amount)} ₽</p>
          </div>
        </div>

        <fieldset className="loan-form__contacts">
          <legend className="loan-form__subtitle">Contact Information</legend>
          <div className="loan-form__grid">
            {LOAN_FORM_FIELDS.map((field) => {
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
};
