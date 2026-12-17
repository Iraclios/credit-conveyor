import './RatesTable.scss';

const ROWS: { term: string; value: string[] }[] = [
  { term: 'Card currency', value: ['Rubles, dollars, euro'] },
  { term: 'Interest free period', value: ['0% up to 160 days'] },
  { term: 'Payment system', value: ['Mastercard, Visa'] },
  { term: 'Maximum credit limit on the card', value: ['600 000 ₽'] },
  {
    term: 'Replenishment and withdrawal',
    value: ['At any ATM. Top up your credit card for free with cash or transfer from other cards'],
  },
  { term: 'Max cashback per month', value: ['15 000 ₽'] },
  {
    term: 'Transaction Alert',
    value: [
      '60 ₽ — SMS or push notifications',
      '0 ₽ — card statement, information about transactions in the online bank',
    ],
  },
];

export function RatesTable() {
  return (
    <section className="rates" aria-label="Rates and conditions">
      <dl className="rates__list">
        {ROWS.map(({ term, value }) => (
          <div key={term} className="rates__row">
            <dt className="rates__term">{term}</dt>
            <dd className="rates__value">
              {value.map((line) => (
                <span key={line} className="rates__line">
                  {line}
                </span>
              ))}
            </dd>
          </div>
        ))}
      </dl>
    </section>
  );
}
