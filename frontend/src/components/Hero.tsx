import cardImage from '../assets/images/card.jpg';
import { HERO_STATS } from '../constants/hero';
import { LOAN_FORM_ID } from '../constants/loanForm';
import { scrollToElement } from '../utils/scroll';
import { Button } from './Button';
import { Tooltip } from './Tooltip';
import './Hero.scss';

export const Hero = () => (
  <section className="hero">
    <div className="hero__content">
      <h1 className="hero__title">Platinum digital credit card</h1>
      <p className="hero__text">
        Our best credit card. Suitable for everyday spending and shopping.
        <br />
        Cash withdrawals and transfers without commission and interest.
      </p>
      <ul className="hero__stats">
        {HERO_STATS.map(({ value, label, hint }) => (
          <li key={value} className="hero__stat">
            <Tooltip content={hint}>
              <p className="hero__stat-value">{value}</p>
              <p className="hero__stat-label">{label}</p>
            </Tooltip>
          </li>
        ))}
      </ul>
      <Button type="button" onClick={() => scrollToElement(LOAN_FORM_ID)}>
        Apply for card
      </Button>
    </div>
    <img className="hero__image" src={cardImage} alt="Platinum digital credit card" />
  </section>
);
