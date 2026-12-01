
import { useState } from "react";
import { NavLink, useNavigate } from "react-router-dom";
import { useTheme } from "../../context/ThemeContext";
import { useAuth } from "../../context/AuthContext";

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
  type LucideIcon,
} from "lucide-react";

// Navigation item type
type NavigationItem = {
  name: string;
  path: string;
  icon: LucideIcon;
};

// Navigation items
const navigationItems: NavigationItem[] = [
  { name: "Dashboard", path: "/dashboard", icon: LayoutDashboard },
  { name: "Requests", path: "/victim-requests", icon: ClipboardList },
  { name: "Map", path: "/map", icon: Map },
  { name: "Operations", path: "/operations", icon: Siren },
  { name: "Resources", path: "/resources", icon: Package },
  { name: "Aid", path: "/donations", icon: HandCoins },
  { name: "Decisions", path: "/decision-support", icon: ChartNoAxesCombined },
];

function Navbar() {
  const { isDarkMode, toggleTheme } = useTheme();
  const { session, logout } = useAuth();
  const navigate = useNavigate();
  const [isMenuOpen, setIsMenuOpen] = useState<boolean>(false);
  const [notice, setNotice] = useState("");

  // Close mobile menu after selecting a navigation item
  const closeMobileMenu = (): void => {
    setIsMenuOpen(false);
  };

  return (
    <header
      className="
        fixed
        top-0
        left-0
        right-0
        z-50

        border-b
        border-slate-700/70

        bg-[#0f172a]
        text-white
      "
    >
      {/* Main Navbar */}
      <div
        className="
          flex
          min-h-20
          items-center
          justify-between
          px-6
          py-3
        "
      >
        {/* Logo */}
        <NavLink
          to="/dashboard"
          className="text-2xl font-bold text-white"
        >
          DRRAS
          <span className="text-emerald-400">
            .Net
          </span>
        </NavLink>

        {/* Desktop Navigation */}
        <nav className="hidden flex-wrap items-center gap-2 lg:flex">
          {navigationItems.map((item) => {
            const Icon = item.icon;

            return (
              <NavLink
                key={item.path}
                to={item.path}
                className={({ isActive }) =>
                  `
                  flex
                  h-9
                  items-center
                  justify-center
                  gap-2

                  rounded-full

                  px-4

                  text-sm
                  font-medium
                  whitespace-nowrap

                  transition-all
                  duration-200

                  ${
                    isActive
                      ? "bg-[#2b3b55] text-emerald-400"
                      : "bg-[#1e2a40] text-slate-200 hover:bg-[#2b3b55] hover:text-white"
                  }
                  `
                }
              >
                <Icon
                  size={16}
                  strokeWidth={2.2}
                  className="shrink-0 text-blue-400"
                />

                <span>{item.name}</span>
              </NavLink>
            );
          })}
        </nav>

        {/* Right Section */}
        <div className="flex items-center gap-4">
          {/* Theme Toggle */}
          <button
            type="button"
            onClick={toggleTheme}
            aria-label="Toggle color theme"
            className="
              flex
              h-10
              w-10
              items-center
              justify-center

              rounded-xl

              border
              border-slate-700

              bg-[#1e2a40]

              text-yellow-400

              transition
              hover:bg-[#2b3b55]
            "
          >
            {isDarkMode ? (
              <Sun size={19} strokeWidth={2} />
            ) : (
              <Moon size={19} strokeWidth={2} />
            )}
          </button>

          {/* Notification */}
          <button
            type="button"
            onClick={() => {
              if (!session) {
                navigate("/login");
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
            }}
            aria-label={session ? "Sign out" : "Sign in"}
            className="flex h-10 items-center gap-2 rounded-full bg-slate-100 px-3 text-sm font-medium text-blue-700"
          >
            <UserRound size={18} strokeWidth={2.5} />
            <span className="hidden xl:inline">{session ? session.role : "Sign in"}</span>
          </button>

          {/* Mobile Menu Button */}
          <button
            type="button"
            aria-label="Toggle navigation menu"
            aria-expanded={isMenuOpen}
            onClick={() => setIsMenuOpen((previous) => !previous)}
            className="
              rounded-lg
              p-2

              text-slate-300

              transition
              hover:bg-[#1e2a40]
              hover:text-white

              lg:hidden
            "
          >
            {isMenuOpen ? (
              <X size={22} />
            ) : (
              <Menu size={22} />
            )}
          </button>
        </div>
      </div>

      {/* Mobile Navigation */}
      {isMenuOpen && (
        <nav
          className="
            border-t
            border-slate-700/70

            bg-[#0f172a]

            px-6
            py-4

            lg:hidden
          "
        >
          <div className="flex flex-col gap-2">
            {navigationItems.map((item) => {
              const Icon = item.icon;

              return (
                <NavLink
                  key={item.path}
                  to={item.path}
                  onClick={closeMobileMenu}
                  className={({ isActive }) =>
                    `
                    flex
                    items-center
                    gap-3

                    rounded-full

                    px-4
                    py-3

                    text-sm
                    font-medium

                    transition

                    ${
                      isActive
                        ? "bg-[#2b3b55] text-emerald-400"
                        : "bg-[#1e2a40] text-slate-300 hover:bg-[#2b3b55] hover:text-white"
                    }
                    `
                  }
                >
                  <Icon
                    size={17}
                    strokeWidth={2.2}
                    className="shrink-0 text-blue-400"
                  />

                  <span>{item.name}</span>
                </NavLink>
              );
            })}
          </div>
        </nav>
      )}
      {notice && <p className="px-6 pb-3 text-xs text-amber-200">{notice}</p>}
    </header>
  );
}

export default Navbar;