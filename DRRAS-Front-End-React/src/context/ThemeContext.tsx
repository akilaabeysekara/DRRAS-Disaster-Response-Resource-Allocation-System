import {
  createContext,
  useContext,
  useEffect,
  useState,
  type ReactNode,
} from "react";

// Theme context type
type ThemeContextType = {
  isDarkMode: boolean;
  toggleTheme: () => void;
};

// Theme provider props type
type ThemeProviderProps = {
  children: ReactNode;
};

// Create context with an initial undefined value
const ThemeContext = createContext<ThemeContextType | undefined>(
  undefined
);

// Theme Provider
export function ThemeProvider({
  children,
}: ThemeProviderProps) {
  const [isDarkMode, setIsDarkMode] = useState<boolean>(() => {
    const savedTheme = localStorage.getItem("drras-theme");

    if (savedTheme) {
      return savedTheme === "dark";
    }

    return window.matchMedia(
      "(prefers-color-scheme: dark)"
    ).matches;
  });

  useEffect(() => {
    const root = document.documentElement;

    root.classList.toggle("dark", isDarkMode);

    localStorage.setItem(
      "drras-theme",
      isDarkMode ? "dark" : "light"
    );
  }, [isDarkMode]);

  const toggleTheme = (): void => {
    setIsDarkMode((previous) => !previous);
  };

  return (
    <ThemeContext.Provider
      value={{ isDarkMode, toggleTheme }}
    >
      {children}
    </ThemeContext.Provider>
  );
}

// Custom hook
export function useTheme(): ThemeContextType {
  const context = useContext(ThemeContext);

  if (!context) {
    throw new Error(
      "useTheme must be used inside a ThemeProvider"
    );
  }

  return context;
}