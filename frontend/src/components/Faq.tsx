import { FAQ_SECTIONS } from '../constants/faq';
import { Accordion } from './Accordion';
import './Faq.scss';

export const Faq = () => (
  <div className="faq">
    {FAQ_SECTIONS.map(({ title, items }) => (
      <section key={title} className="faq__section">
        <h2 className="faq__title">{title}</h2>
        <Accordion items={items.map(({ q, a }) => ({ title: q, content: a }))} defaultOpen={[0]} />
      </section>
    ))}
  </div>
);
