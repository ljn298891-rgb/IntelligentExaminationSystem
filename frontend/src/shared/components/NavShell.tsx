import type { MouseEventHandler, ReactNode } from 'react';
import { NavLink } from 'react-router-dom';

export interface NavItem {
  label: string;
  href: string;
  onClick?: MouseEventHandler<HTMLAnchorElement>;
}

interface NavShellProps {
  title: string;
  subtitle?: string;
  badge?: string;
  navItems?: NavItem[];
  children?: ReactNode;
}

export function NavShell({
  title,
  subtitle,
  badge,
  navItems = [],
  children
}: NavShellProps) {
  return (
    <div className="nav-shell">
      <header className="nav-shell__header">
        <div>
          {badge ? <p className="eyebrow">{badge}</p> : null}
          <h1>{title}</h1>
          {subtitle ? <p className="nav-shell__subtitle">{subtitle}</p> : null}
        </div>

        {navItems.length > 0 ? (
          <nav aria-label={`${title} navigation`} className="nav-shell__nav">
            {navItems.map((item) => (
              <NavLink
                key={item.href}
                className="nav-shell__link"
                to={item.href}
                onClick={item.onClick}
              >
                {item.label}
              </NavLink>
            ))}
          </nav>
        ) : null}
      </header>

      <section className="nav-shell__body">{children}</section>
    </div>
  );
}
