import './Steps.scss';

const STEPS = [
  'Fill out an online application - you do not need to visit the bank',
  "Find out the bank's decision immediately after filling out the application",
  'The bank will deliver the card free of charge, wherever convenient, to your city',
];

export function Steps() {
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
}
