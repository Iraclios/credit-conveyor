import { Button } from './Button';
import cardImage from '../assets/images/card.jpg';
import './Hero.scss';

const STATS = [
  {
    value: 'Up to 160 days',
    label: 'No percent',
    hint: 'When repaying the full debt up to 160 days.',
  },
  { value: 'Up to 600 000 ₽', label: 'Credit limit', hint: 'Over the limit will accrue percent' },
  { value: '0 ₽', label: 'Card service is free', hint: 'Promotion valid until December 31, 2022.' },
];

export function Hero() {
  return (
    <section className="hero">
      <div className="hero__content">
        <h1 className="hero__title">Platinum digital credit card</h1>
        <p className="hero__text">
          Our best credit card. Suitable for everyday spending and shopping.
          <br />
          Cash withdrawals and transfers without commission and interest.
        </p>
        <dl className="hero__stats">
          {STATS.map(({ value, label, hint }, i) => (
            <div key={value} className="hero__stat" tabIndex={0} aria-describedby={`hint-${i}`}>
              <dt className="hero__stat-value">{value}</dt>
              <dd className="hero__stat-label">{label}</dd>
              <dd id={`hint-${i}`} className="hero__tooltip" role="tooltip">
                {hint}
              </dd>
            </div>
          ))}
        </dl>
        <Button type="button">Apply for card</Button>
      </div>
      <img className="hero__image" src={cardImage} alt="Platinum digital credit card" />
    </section>
  );
}
