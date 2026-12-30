import { Link, NavLink } from 'react-router-dom';
import { Button } from './Button';
import './Header.scss';
import { HEADER_LINKS } from '../constants/navigation';

export const Header = () => {
  return (
    <header className="header">
      <div className="header__inner container">
        <Link to="/loan" className="header__logo">
          NeoBank
        </Link>
        <nav className="header__nav" aria-label="Main">
          <NavLink
            to="/loan"
            className={({ isActive }) => `header__link${isActive ? ' header__link--active' : ''}`}
          >
            Credit card
          </NavLink>
          {HEADER_LINKS.map((name) => (
            <a key={name} href="#" className="header__link">
              {name}
            </a>
          ))}
        </nav>
        <Button className="header__button" type="button">
          Online Bank
        </Button>
      </div>
    </header>
  );
};
