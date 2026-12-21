import { useEffect, useLayoutEffect, useMemo, useRef, useState } from "react";
import { NavLink, useLocation, useNavigate } from "react-router-dom";
import { useAnnounce } from "../../lib/alerts";
import { useTheme } from "../../context/ThemeContext";
import { useAuth } from "../../context/AuthContext";
import { canSee, navigation, roleName, type NavItem } from "../../lib/roles";
import BrandMark from "./BrandMark";

import {
  Sun,
  Moon,
  UserRound,
  Menu,
  X,
  LayoutDashboard,
  ClipboardList,
  Package,
  HandCoins,
  ChartNoAxesCombined,
  Map,
  Siren,
  Bell,
  CloudSun,
  House,
  Users,
  FileBarChart,
  LogIn,
  LogOut,
  ChevronDown,
  type LucideIcon,
} from "lucide-react";

const icons: Record<string, LucideIcon> = {
  "/dashboard": LayoutDashboard,
  "/victim-requests": ClipboardList,
  "/operations": Siren,
  "/alerts": Bell,
  "/weather": CloudSun,
  "/damage": House,
  "/donations": HandCoins,
  "/map": Map,
  "/resources": Package,
  "/aid": Package,
  "/decision-support": ChartNoAxesCombined,
  "/reports": FileBarChart,
  "/users": Users,
};

const iconButton =
  "flex h-10 w-10 items-center justify-center rounded-lg border border-white/10 bg-white/5 text-slate-100 transition hover:bg-white/10 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-sky-300";

const moreClass =
  "flex h-10 shrink-0 items-center gap-1.5 rounded-lg px-3 text-sm font-medium whitespace-nowrap";

/** How many links fit in a centered row, reserving the More control for the rest. */
export function fitCenteredCount(widths: number[], moreWidth: number, maxWidth: number, gap = 4): number {
  let used = 0;
  for (let index = 0; index < widths.length; index += 1) {
    const gapBefore = index > 0 ? gap : 0;
    const remaining = widths.length - (index + 1);
    const reserve = remaining > 0 ? gap + moreWidth : 0;
    if (used + gapBefore + widths[index] + reserve > maxWidth) {
      return index;
    }
    used += gapBefore + widths[index];
  }
  return widths.length;
}

function ItemIcon({ item }: { item: NavItem }) {
  const Icon = icons[item.path] ?? LayoutDashboard;
  return <Icon size={16} strokeWidth={2.2} className="shrink-0 text-sky-300" />;
}

function linkClass(isActive: boolean, mobile = false) {
  const shape = mobile
    ? "flex h-11 items-center gap-3 rounded-lg px-3 text-sm font-medium"
    : "flex h-10 shrink-0 items-center gap-2 rounded-lg px-3 text-sm font-medium whitespace-nowrap";
  const tone = isActive
    ? "bg-sky-400/15 text-sky-100 ring-1 ring-sky-300/40"
    : "text-slate-200 hover:bg-white/10 hover:text-white";
  return `${shape} ${tone} transition focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-sky-300`;
}

function Navbar() {
  const { isDarkMode, toggleTheme } = useTheme();
  const { session, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [isMenuOpen, setIsMenuOpen] = useState(false);
  const [notice, setNotice] = useState("");
  useAnnounce(notice);
  const [moreOpen, setMoreOpen] = useState(false);
  const items = useMemo(
    () => navigation.filter((item) => canSee(item.access, session?.role)),
    [session?.role],
  );
  const slotRef = useRef<HTMLDivElement>(null);
  const measureRef = useRef<HTMLDivElement>(null);
  const menuRef = useRef<HTMLElement>(null);
  const menuToggleRef = useRef<HTMLButtonElement>(null);
  const moreRef = useRef<HTMLDivElement>(null);
  const [fitCount, setFitCount] = useState(items.length);

  useEffect(() => {
    setIsMenuOpen(false);
    setMoreOpen(false);
  }, [location.pathname]);

  useEffect(() => {
    if (!isMenuOpen && !moreOpen) {
      return;
    }

    const onPointerDown = (event: PointerEvent) => {
      const target = event.target;
      if (!(target instanceof Node)) {
        return;
      }
      if (isMenuOpen) {
        const insideMenu = menuRef.current?.contains(target) ?? false;
        const onToggle = menuToggleRef.current?.contains(target) ?? false;
        if (!insideMenu && !onToggle) {
          setIsMenuOpen(false);
        }
      }
      if (moreOpen && moreRef.current && !moreRef.current.contains(target)) {
        setMoreOpen(false);
      }
    };

    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key !== "Escape") {
        return;
      }
      setIsMenuOpen(false);
      setMoreOpen(false);
    };

    document.addEventListener("pointerdown", onPointerDown);
    document.addEventListener("keydown", onKeyDown);
    return () => {
      document.removeEventListener("pointerdown", onPointerDown);
      document.removeEventListener("keydown", onKeyDown);
    };
  }, [isMenuOpen, moreOpen]);

  useLayoutEffect(() => {
    const slot = slotRef.current;
    const measure = measureRef.current;
    if (!slot || !measure) {
      return;
    }

    const measureFit = () => {
      const widths = [...measure.querySelectorAll<HTMLElement>("[data-nav-item]")].map((node) => node.offsetWidth);
      const moreWidth = measure.querySelector<HTMLElement>("[data-nav-more]")?.offsetWidth ?? 0;
      const count = fitCenteredCount(widths, moreWidth, slot.clientWidth);
      setFitCount((current) => (current === count ? current : count));
    };

    measureFit();
    const observer = new ResizeObserver(measureFit);
    observer.observe(slot);
    return () => observer.disconnect();
  }, [items]);

  const shown = items.slice(0, fitCount);
  const overflow = items.slice(fitCount);
  const overflowActive = overflow.some((item) => location.pathname === item.path);

  const closeMobileMenu = () => setIsMenuOpen(false);

  function signAction() {
    if (!session) {
      navigate("/login");
      return;
    }
    if (!window.confirm("Are you sure you want to sign out?")) {
      return;
    }
    logout()
      .then(() => {
        setNotice("");
        navigate("/login");
      })
      .catch((reason: unknown) => {
        setNotice(reason instanceof Error ? reason.message : "Logout failed");
        navigate("/login");
      });
  }

  return (
    <header className="sticky top-0 z-50 border-b border-white/10 bg-[#07182e] text-white">
      <div className="mx-auto flex h-16 max-w-screen-2xl items-center gap-3 px-4 sm:px-6 lg:px-8">
        <NavLink to="/dashboard" className="flex shrink-0 items-center gap-2.5 rounded-lg focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-sky-300" onClick={closeMobileMenu}>
          <BrandMark />
          <span className="leading-tight">
            <span className="block text-lg font-bold tracking-wide text-white">DRRAS</span>
            <span className="hidden text-[11px] text-slate-300 sm:block">Disaster response</span>
          </span>
        </NavLink>

        <div ref={slotRef} className="hidden min-w-0 flex-1 items-center justify-center lg:flex">
          <nav className="flex items-center gap-1" aria-label="Primary">
            {shown.map((item) => (
              <NavLink key={item.path} to={item.path} className={({ isActive }) => linkClass(isActive)}>
                <ItemIcon item={item} />
                <span>{item.name}</span>
              </NavLink>
            ))}
            {overflow.length > 0 && (
              <div className="relative" ref={moreRef}>
                <button
                  type="button"
                  className={`${moreClass} ${overflowActive ? "bg-sky-400/15 text-sky-100 ring-1 ring-sky-300/40" : "text-slate-200 hover:bg-white/10 hover:text-white"} focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-sky-300`}
                  aria-expanded={moreOpen}
                  aria-haspopup="menu"
                  onClick={() => setMoreOpen((open) => !open)}
                >
                  More
                  <ChevronDown size={14} className={`transition ${moreOpen ? "rotate-180" : ""}`} />
                </button>
                {moreOpen && (
                  <div role="menu" className="absolute right-0 z-50 mt-2 min-w-52 rounded-xl border border-white/10 bg-[#07182e] p-1.5 shadow-xl">
                    {overflow.map((item) => (
                      <NavLink
                        key={item.path}
                        to={item.path}
                        role="menuitem"
                        onClick={() => setMoreOpen(false)}
                        className={({ isActive }) =>
                          `flex items-center gap-2 rounded-lg px-3 py-2 text-sm ${isActive ? "bg-sky-400/15 text-sky-100" : "text-slate-200 hover:bg-white/10"}`
                        }
                      >
                        <ItemIcon item={item} />
                        {item.name}
                      </NavLink>
                    ))}
                  </div>
                )}
              </div>
            )}
          </nav>
          <div ref={measureRef} className="pointer-events-none invisible absolute flex gap-1" aria-hidden="true">
            {items.map((item) => (
              <span key={item.path} data-nav-item className={linkClass(false)}>
                <ItemIcon item={item} />
                <span>{item.name}</span>
              </span>
            ))}
            <span data-nav-more className={`${moreClass} text-slate-200`}>
              More
              <ChevronDown size={14} />
            </span>
          </div>
        </div>

        <div className="ml-auto flex shrink-0 items-center gap-2">
          <button type="button" onClick={toggleTheme} aria-label="Toggle color theme" className={iconButton}>
            {isDarkMode ? <Sun size={18} /> : <Moon size={18} className="text-sky-200" />}
          </button>

          {session && (
            <NavLink
              to="/account"
              aria-label={roleName(session.role) ?? "Account"}
              className={({ isActive }) =>
                `flex h-10 items-center gap-2 rounded-lg px-2.5 text-sm font-medium sm:px-3 ${
                  isActive ? "bg-sky-400/15 text-sky-100 ring-1 ring-sky-300/40" : "text-slate-200 hover:bg-white/10"
                }`
              }
            >
              <UserRound size={18} className="shrink-0 text-sky-300" />
              <span className="text-white">{roleName(session.role)}</span>
            </NavLink>
          )}

          <button
            type="button"
            onClick={signAction}
            aria-label={session ? "Sign out" : "Sign in"}
            className="flex h-10 items-center gap-2 rounded-lg bg-emerald-600 px-3 text-sm font-medium text-white transition hover:bg-emerald-500 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-sky-300"
          >
            {session ? <LogOut size={18} /> : <LogIn size={18} />}
            <span className="hidden md:inline">{session ? "Sign out" : "Sign in"}</span>
          </button>

          <button
            ref={menuToggleRef}
            type="button"
            aria-label="Toggle navigation menu"
            aria-expanded={isMenuOpen}
            aria-controls="mobile-navigation"
            onClick={() => setIsMenuOpen((previous) => !previous)}
            className={`${iconButton} lg:hidden`}
          >
            {isMenuOpen ? <X size={18} /> : <Menu size={18} />}
          </button>
        </div>
      </div>

      {isMenuOpen && (
        <nav ref={menuRef} id="mobile-navigation" className="border-t border-white/10 bg-[#07182e] px-4 py-3 lg:hidden" aria-label="Mobile">
          <div className="mx-auto flex max-h-[min(70vh,32rem)] max-w-screen-2xl flex-col gap-1 overflow-y-auto">
            {items.map((item) => {
              const Icon = icons[item.path] ?? LayoutDashboard;
              return (
                <NavLink key={item.path} to={item.path} onClick={closeMobileMenu} className={({ isActive }) => linkClass(isActive, true)}>
                  <Icon size={17} strokeWidth={2.2} className="shrink-0 text-sky-300" />
                  <span>{item.name}</span>
                </NavLink>
              );
            })}
          </div>
        </nav>
      )}
      {notice && <p className="px-4 pb-3 text-xs text-amber-200 sm:px-6">{notice}</p>}
    </header>
  );
}

export default Navbar;
