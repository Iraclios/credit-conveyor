import './RatesTable.scss';
import { RATES_ROWS } from '../constants/rates';

export const RatesTable = () => {
  return (
    <section className="rates" aria-label="Rates and conditions">
      <dl className="rates__list">
        {RATES_ROWS.map(({ term, value }) => (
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
};
