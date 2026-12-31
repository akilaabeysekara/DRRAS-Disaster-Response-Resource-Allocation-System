import { useLayoutEffect } from "react";
import { useLocation } from "react-router-dom";
import { scrollPage } from "../../lib/scrollPage";

function currentPath(): string {
  return `${window.location.pathname}${window.location.search}${window.location.hash}`;
}

function ScrollToTop() {
  const { pathname, search, hash } = useLocation();

  useLayoutEffect(() => {
    if ("scrollRestoration" in window.history) {
      window.history.scrollRestoration = "manual";
    }
  }, []);

  useLayoutEffect(() => {
    scrollPage(hash);
    const frame = window.requestAnimationFrame(() => scrollPage(hash));
    return () => window.cancelAnimationFrame(frame);
  }, [pathname, search, hash]);

  useLayoutEffect(() => {
    const onClick = (event: MouseEvent) => {
      if (event.defaultPrevented || event.button !== 0 || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) {
        return;
      }
      const node = event.target;
      if (!(node instanceof Element)) {
        return;
      }
      const link = node.closest("a[href]");
      if (!(link instanceof HTMLAnchorElement) || link.target === "_blank" || link.hasAttribute("download")) {
        return;
      }
      const next = new URL(link.href, window.location.href);
      if (next.origin !== window.location.origin) {
        return;
      }
      const destination = `${next.pathname}${next.search}${next.hash}`;
      if (destination === currentPath()) {
        window.requestAnimationFrame(() => scrollPage(next.hash));
      }
    };

    document.addEventListener("click", onClick);
    return () => document.removeEventListener("click", onClick);
  }, []);

  return null;
}

export default ScrollToTop;
