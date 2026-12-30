import './Steps.scss';
import { STEPS } from '../constants/steps';

export const Steps = () => {
  return (
    <section className="steps">
      <h2 className="steps__title">How to get a card</h2>
      <ol className="steps__list">
        {STEPS.map((text, i) => (
          <li key={text} className="steps__item">
            <span className="steps__number">{i + 1}</span>
            <p className="steps__text">{text}</p>
          </li>
        ))}
      </ol>
    </section>
  );
};
