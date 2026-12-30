import './Cashback.scss';
import { CASHBACK_ITEMS } from '../constants/cashback';

export const Cashback = () => {
  return (
    <section className="cashback" aria-label="Cashback">
      <ul className="cashback__list">
        {CASHBACK_ITEMS.map(({ text, percent, accent }) => (
          <li key={text} className={`cashback__item${accent ? ' cashback__item--accent' : ''}`}>
            <p className="cashback__text">{text}</p>
            <p className="cashback__percent">{percent}</p>
          </li>
        ))}
      </ul>
    </section>
  );
};
