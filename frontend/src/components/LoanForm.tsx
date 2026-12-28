import { FormProvider, useForm, useWatch } from 'react-hook-form';
import {
  LOAN_FORM_ID,
  PRESCORING_DEFAULTS,
  PRESCORING_FIELDS,
  SUBMIT_DELAY_MS,
} from '../constants/loanForm';
import type { PrescoringFormValues } from '../types/form';
import { formatNumber } from '../utils/format';
import { AmountField } from './AmountField';
import { Button } from './Button';
import { Divider } from './Divider';
import { FormField } from './FormField';
import { Input } from './Input';
import { Select } from './Select';
import './LoanForm.scss';

export const LoanForm = () => {
  const methods = useForm<PrescoringFormValues>({
    mode: 'onTouched',
    defaultValues: PRESCORING_DEFAULTS,
  });
  const {
    register,
    handleSubmit,
    control,
    formState: { errors, touchedFields, isSubmitting },
  } = methods;
  const values = useWatch({ control });

  const onSubmit = async () => {
    // Имитация отправки: здесь будет запрос к бэкенду в следующих заданиях
    await new Promise((resolve) => setTimeout(resolve, SUBMIT_DELAY_MS));
  };

  return (
    <FormProvider {...methods}>
      <section id={LOAN_FORM_ID} className="loan-form">
        <form onSubmit={handleSubmit(onSubmit)} noValidate>
          <div className="loan-form__top">
            <div className="loan-form__left">
              <div className="loan-form__head">
                <h2 className="loan-form__title">Customize your card</h2>
                <span className="loan-form__step">Step 1 of 5</span>
              </div>
              <AmountField />
            </div>
            <Divider
              orientation="vertical"
              variant="dashed"
              color="#c4c4c4"
              className="loan-form__divider"
            />
            <div className="loan-form__summary">
              <h3 className="loan-form__summary-title">You have chosen the amount</h3>
              <p className="loan-form__summary-value">
                {typeof values.amount === 'number' && Number.isFinite(values.amount)
                  ? `${formatNumber(values.amount)} ₽`
                  : '—'}
              </p>
            </div>
          </div>

          <fieldset className="loan-form__contacts">
            <legend className="loan-form__subtitle">Contact Information</legend>
            <div className="loan-form__grid">
              {PRESCORING_FIELDS.map((field) => {
                if (field.kind === 'select') {
                  return (
                    <FormField key={field.name} id={field.name} label={field.label} required>
                      <Select
                        id={field.name}
                        options={field.options}
                        {...register(field.name, { valueAsNumber: true })}
                      />
                    </FormField>
                  );
                }

                const { onChange, ...rest } = register(field.name, {
                  required: field.required,
                  pattern: field.pattern,
                  validate: field.validate,
                });
                const error = errors[field.name]?.message;
                const success = Boolean(touchedFields[field.name] && !error && values[field.name]);

                return (
                  <FormField
                    key={field.name}
                    id={field.name}
                    label={field.label}
                    required={Boolean(field.required)}
                    error={error}
                  >
                    <Input
                      id={field.name}
                      type={field.type ?? 'text'}
                      placeholder={field.placeholder}
                      maxLength={field.maxLength}
                      inputMode={field.inputMode}
                      error={Boolean(error)}
                      success={success}
                      {...rest}
                      onChange={(e) => {
                        if (field.mask) e.target.value = field.mask(e.target.value);
                        return onChange(e);
                      }}
                    />
                  </FormField>
                );
              })}
            </div>
          </fieldset>

          <Button type="submit" loading={isSubmitting} className="loan-form__submit">
            Continue
          </Button>
        </form>
      </section>
    </FormProvider>
  );
};
