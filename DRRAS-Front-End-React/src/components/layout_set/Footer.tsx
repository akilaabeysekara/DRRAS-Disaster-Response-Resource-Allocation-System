import type { ReactNode } from "react";
import { Link } from "react-router-dom";
import { ChevronRight, Globe, Headphones, Info, Link2, Phone } from "lucide-react";
import BrandMark from "./BrandMark";
import { emergencyContacts, fireContact } from "../../lib/emergencyContacts";

const PRODUCT_VERSION = "v1.0.0";

const toneClass: Record<string, string> = {
  red: "bg-red-600",
  blue: "bg-blue-600",
  green: "bg-green-600",
  amber: "bg-amber-500",
};

function FooterLink({ to, children }: { to: string; children: ReactNode }) {
  return (
    <li>
      <Link
        to={to}
        className="group inline-flex min-h-11 items-center gap-2 rounded-md text-sm text-slate-300 transition hover:text-white focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-sky-300"
      >
        <ChevronRight size={14} className="text-sky-300 transition group-hover:translate-x-0.5" aria-hidden="true" />
        {children}
      </Link>
    </li>
  );
}

function ColumnTitle({ icon: Icon, children }: { icon: typeof Link2; children: ReactNode }) {
  return (
    <h2 className="flex items-center gap-2 text-sm font-semibold text-white">
      <Icon size={16} className="text-sky-300" aria-hidden="true" />
      {children}
    </h2>
  );
}

function Footer() {
  return (
    <footer className="mt-auto w-full shrink-0 text-slate-200">
      <div className="relative overflow-hidden bg-gradient-to-b from-[#0a2140] via-[#07182e] to-[#061426]">
        <Landscape />
        <div className="relative z-10 mx-auto grid max-w-screen-2xl gap-10 px-4 py-12 pb-36 sm:px-6 md:grid-cols-2 lg:grid-cols-[1.35fr_0.9fr_0.9fr_0.95fr_1.15fr] lg:gap-8 lg:px-8">
          <section className="max-w-md">
            <div className="flex items-center gap-3">
              <span role="img" aria-label="DRRAS">
                <BrandMark className="h-14 w-12" />
              </span>
              <div>
                <p className="text-2xl font-bold tracking-wide text-white">DRRAS</p>
                <p className="text-xs text-slate-300">Disaster Response & Resource Allocation System</p>
              </div>
            </div>
            <p className="mt-4 text-sm leading-6 text-slate-300">
              A unified platform to report disasters, coordinate resources, support affected people, and enable faster, smarter, and more transparent emergency response in Sri Lanka.
            </p>
            <div className="mt-5 flex items-center gap-3">
              <Link
                to="/"
                aria-label="DRRAS home"
                className="flex h-11 w-11 items-center justify-center rounded-full border border-white/15 bg-white/5 text-sky-200 transition hover:bg-white/15 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-sky-300"
              >
                <Globe size={18} aria-hidden="true" />
              </Link>
            </div>
          </section>

          <nav aria-labelledby="footer-quick-links">
            <ColumnTitle icon={Link2}>
              <span id="footer-quick-links">Quick Links</span>
            </ColumnTitle>
            <ul className="mt-4 space-y-1">
              <FooterLink to="/operations">Report Disaster</FooterLink>
              <FooterLink to="/victim-requests">Request Help</FooterLink>
              <FooterLink to="/operations?tab=shelters">Find Shelter</FooterLink>
              <FooterLink to="/donations">Donate</FooterLink>
              <FooterLink to="/help#emergency-guide">Emergency Guide</FooterLink>
            </ul>
          </nav>

          <nav aria-labelledby="footer-support">
            <ColumnTitle icon={Headphones}>
              <span id="footer-support">Support</span>
            </ColumnTitle>
            <ul className="mt-4 space-y-1">
              <FooterLink to="/help">Help Center</FooterLink>
              <FooterLink to="/contact">Contact Us</FooterLink>
              <FooterLink to="/report-issue">Report an Issue</FooterLink>
              <FooterLink to="/faqs">FAQs</FooterLink>
            </ul>
          </nav>

          <nav aria-labelledby="footer-about">
            <ColumnTitle icon={Info}>
              <span id="footer-about">About DRRAS</span>
            </ColumnTitle>
            <ul className="mt-4 space-y-1">
              <FooterLink to="/about">About the System</FooterLink>
              <FooterLink to="/objectives">Our Objectives</FooterLink>
              <FooterLink to="/privacy">Privacy Policy</FooterLink>
              <FooterLink to="/terms">Terms of Service</FooterLink>
            </ul>
          </nav>

          <section aria-labelledby="footer-emergency">
            <ColumnTitle icon={Phone}>
              <span id="footer-emergency">Emergency Contacts</span>
            </ColumnTitle>
            <ul className="mt-4 space-y-3">
              {emergencyContacts.map((contact) => (
                <li key={contact.number}>
                  <a
                    href={contact.tel}
                    className="flex min-h-14 items-center gap-3 rounded-xl border border-white/10 bg-[#0c2744]/80 px-3 py-2 transition hover:border-sky-300/40 hover:bg-[#123456] focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-sky-300"
                  >
                    <span className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-full text-white ${toneClass[contact.tone]}`}>
                      <Phone size={18} aria-hidden="true" />
                    </span>
                    <span>
                      <span className="block text-lg font-semibold leading-5 text-white">{contact.number}</span>
                      <span className="block text-xs text-slate-300">{contact.service}</span>
                    </span>
                  </a>
                </li>
              ))}
            </ul>
            <p className="mt-3 text-xs leading-5 text-slate-400">
              Fire and rescue:{" "}
              <a className="font-semibold text-amber-200 underline-offset-2 hover:underline" href={fireContact.tel}>
                {fireContact.number}
              </a>
              . These are official service numbers. DRRAS does not replace them.
            </p>
          </section>
        </div>
      </div>

      <div className="border-t border-white/10 bg-[#050d18]">
        <div className="mx-auto flex max-w-screen-2xl flex-col gap-3 px-4 py-4 pr-24 text-xs text-slate-400 sm:px-6 lg:flex-row lg:items-center lg:justify-between lg:px-8 lg:pr-28">
          <p>© 2026 DRRAS. All rights reserved.</p>
          <p className="text-slate-300">Disaster Response & Resource Allocation System — Sri Lanka</p>
          <div className="flex items-center gap-4">
            <span className="inline-flex items-center gap-2 text-slate-200">
              <SriLankaFlag />
              Sri Lanka
            </span>
            <span className="rounded-full border border-white/15 px-2 py-1 font-medium text-slate-300">{PRODUCT_VERSION}</span>
          </div>
        </div>
      </div>
    </footer>
  );
}

function SriLankaFlag() {
  return (
    <img
      src="/flags/sri-lanka.svg"
      alt=""
      className="h-5 w-10 shrink-0 shadow-sm"
    />
  );
}

function Landscape() {
  return (
    <svg
      className="pointer-events-none absolute inset-x-0 bottom-0 h-40 w-full text-[#04101c]"
      viewBox="0 0 1440 220"
      preserveAspectRatio="none"
      aria-hidden="true"
    >
      <path fill="#0c3058" d="M0 150 180 90l140 40 160-70 200 60 180-80 220 70 180-50 180 70v110H0Z" opacity="0.55" />
      <path fill="#08243f" d="M0 170 120 130l90 20 150-50 130 40 170-60 150 50 140-40 160 45 180-30 150 55v85H0Z" />
      <path fill="#06182c" d="M0 190c80-20 120-8 180 6 70 16 90-10 150-4 80 8 120 28 200 18 90-12 140 8 220-6 70-12 120 16 190 8 80-8 150 4 230-8 70-10 110 12 170 6 50-6 80 8 100 10v10H0Z" />
      <g fill="#07111d">
        <path d="M70 168h46l8 28H62Z" />
        <path d="M78 168v-16h10v6h8v-10h10v20" />
        <rect x="86" y="180" width="10" height="16" />
      </g>
    </svg>
  );
}

export default Footer;
