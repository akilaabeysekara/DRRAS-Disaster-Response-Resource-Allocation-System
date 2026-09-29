
import React from "react";
import ReactDOM from "react-dom/client";
// @ts-ignore AppRoutes is currently implemented in JSX without declarations.
import AppRoutes from "./routes/AppRoutes";
// @ts-ignore ThemeContext is currently implemented in JSX without declarations.
import { ThemeProvider } from "./context/ThemeContext";
import "./index.css";

ReactDOM.createRoot(document.getElementById("root")!).render(
  <React.StrictMode>
    <ThemeProvider>
      <AppRoutes />
    </ThemeProvider>
  </React.StrictMode>
);