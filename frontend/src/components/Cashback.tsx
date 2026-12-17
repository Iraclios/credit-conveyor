import './Cashback.scss';

const ITEMS = [
  { text: 'For food delivery, cafes and restaurants', percent: '5%' },
  { text: 'In supermarkets with our subscription', percent: '5%', accent: true },
  { text: "In clothing stores and children's goods", percent: '2%' },
  { text: 'Other purchases and payment of services and fines', percent: '1%', accent: true },
  { text: 'Shopping in online stores', percent: 'up to 3%' },
  { text: 'Purchases from our partners', percent: '30%', accent: true },
];

export function Cashback() {
  return (
    <section className="cashback" aria-label="Cashback">
      <ul className="cashback__list">
        {ITEMS.map(({ text, percent, accent }) => (
          <li key={text} className={`cashback__item${accent ? ' cashback__item--accent' : ''}`}>
            <p className="cashback__text">{text}</p>
            <p className="cashback__percent">{percent}</p>
          </li>
        ))}
      </ul>
    </section>
  );
}
