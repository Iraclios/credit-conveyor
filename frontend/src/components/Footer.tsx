import logo from '../assets/images/logo-neoflex.png';
import './Footer.scss';

const LINKS = [
  'About bank',
  'Ask a Question',
  'Quality of service',
  'Requisites',
  'Press center',
  'Bank career',
  'Investors',
  'Analytics',
  'Business and processes',
  'Compliance and business ethics',
];

export function Footer() {
  return (
    <footer className="footer">
      <div className="footer__inner container">
        <div className="footer__top">
          <img className="footer__logo" src={logo} alt="Neoflex" />
          <address className="footer__contacts">
            <a className="footer__phone" href="tel:+74959842513">
              +7 (495) 984 25 13
            </a>
            <a className="footer__email" href="mailto:info@neoflex.ru">
              info@neoflex.ru
            </a>
          </address>
        </div>
        <nav className="footer__nav" aria-label="Footer">
          {LINKS.map((name) => (
            <a key={name} href="#" className="footer__link">
              {name}
            </a>
          ))}
        </nav>
        <p className="footer__legal">
          We use cookies to personalize our services and improve the user experience of our website.
          Cookies are small files containing information about previous visits to a website. If you
          do not want to use cookies, please change your browser settings
        </p>
      </div>
    </footer>
  );
}
