import moneyIcon from '../assets/icons/money.svg';
import calendarIcon from '../assets/icons/calendar.svg';
import clockIcon from '../assets/icons/clock.svg';
import bagIcon from '../assets/icons/bag.svg';
import cardIcon from '../assets/icons/credit-card.svg';
import './Features.scss';

const FEATURES = [
  {
    icon: moneyIcon,
    title: 'Up to 50 000 ₽',
    text: 'Cash and transfers without commission and percent',
  },
  {
    icon: calendarIcon,
    title: 'Up to 160 days',
    text: 'Without percent on the loan',
    accent: true,
  },
  {
    icon: clockIcon,
    title: 'Free delivery',
    text: 'We will deliver your card by courier at a convenient place and time for you',
  },
  {
    icon: bagIcon,
    title: 'Up to 12 months',
    text: 'No percent. For equipment, clothes and other purchases in installments',
    accent: true,
    wide: true,
  },
  {
    icon: cardIcon,
    title: 'Convenient deposit and withdrawal',
    text: 'At any ATM. Top up your credit card for free with cash or transfer from other cards',
    wide: true,
  },
];

export function Features() {
  return (
    <section className="features" aria-label="Card benefits">
      <ul className="features__list">
        {FEATURES.map(({ icon, title, text, accent, wide }) => (
          <li
            key={title}
            className={`features__item${accent ? ' features__item--accent' : ''}${wide ? ' features__item--wide' : ''}`}
          >
            <img className="features__icon" src={icon} alt="" width={40} height={40} />
            <h2 className="features__title">{title}</h2>
            <p className="features__text">{text}</p>
          </li>
        ))}
      </ul>
    </section>
  );
}
