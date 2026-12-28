import { FEATURES } from '../constants/features';
import './Features.scss';

export const Features = () => {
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
};
