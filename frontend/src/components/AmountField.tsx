import { useFormContext, useWatch } from 'react-hook-form';
import { AMOUNT_MAX, AMOUNT_MIN, AMOUNT_STEP } from '../constants/loanForm';
import type { PrescoringFormValues } from '../types/form';
import { formatNumber } from '../utils/format';
import { Input } from './Input';
import { Label } from './Label';
import { Slider } from './Slider';
import './AmountField.scss';

const RANGE_ERROR = `Amount must be between ${formatNumber(AMOUNT_MIN)} and ${formatNumber(AMOUNT_MAX)}`;

export const AmountField = () => {
  const {
    register,
    setValue,
    control,
    formState: { errors },
  } = useFormContext<PrescoringFormValues>();

  const amount = useWatch({ control, name: 'amount' });
  const error = errors.amount?.message;
  const sliderValue = Number.isFinite(amount)
    ? Math.min(Math.max(amount, AMOUNT_MIN), AMOUNT_MAX)
    : AMOUNT_MIN;

  return (
    <div className="amount">
      <Label htmlFor="amount" className="amount__label">
        Select amount
      </Label>
      <Input
        id="amount"
        type="number"
        inputMode="numeric"
        plain
        error={Boolean(error)}
        className="amount__input"
        {...register('amount', {
          valueAsNumber: true,
          required: 'Enter amount',
          validate: (v) => (v >= AMOUNT_MIN && v <= AMOUNT_MAX) || RANGE_ERROR,
        })}
      />
      <Slider
        aria-label="Amount"
        value={sliderValue}
        min={AMOUNT_MIN}
        max={AMOUNT_MAX}
        step={AMOUNT_STEP}
        onValueChange={(value) =>
          setValue('amount', value, { shouldValidate: true, shouldDirty: true, shouldTouch: true })
        }
      />
      <div className="amount__range">
        <span>{formatNumber(AMOUNT_MIN)}</span>
        <span>{formatNumber(AMOUNT_MAX)}</span>
      </div>
      {error && (
        <p id="amount-error" className="amount__error" role="alert">
          {error}
        </p>
      )}
    </div>
  );
};
