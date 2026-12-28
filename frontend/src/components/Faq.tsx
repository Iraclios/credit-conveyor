import { Accordion } from './Accordion';
import './Faq.scss';
import { FAQ_SECTIONS } from '../constants/faq';

export const Faq = () => {
  return (
    <div className="faq">
      {FAQ_SECTIONS.map(({ title, items }) => (
        <section key={title} className="faq__section">
          <h2 className="faq__title">{title}</h2>
          <div className="faq__list">
            {items.map(({ q, a }) => (
              <Accordion key={q} question={q}>
                {a}
              </Accordion>
            ))}
          </div>
        </section>
      ))}
    </div>
  );
};
