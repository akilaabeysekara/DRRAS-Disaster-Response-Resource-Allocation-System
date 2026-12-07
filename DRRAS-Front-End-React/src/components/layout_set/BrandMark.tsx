export default function BrandMark({ className = "h-9 w-8" }: { className?: string }) {
  return (
    <svg viewBox="0 0 64 72" className={className} role="img" aria-hidden="true">
      <path d="M32 2 58 14v20c0 18-12 30-26 36C18 64 6 52 6 34V14Z" fill="#102847" stroke="#8ec5ff" strokeWidth="2" />
      <path d="M32 8 52 17v16c0 14-9 23-20 28V8Z" fill="#dc2626" />
      <path d="M32 8 12 17v16c0 14 9 23 20 28V8Z" fill="#1d4ed8" />
      <path d="M32 24v16M24 32h16" stroke="#fff" strokeWidth="3.2" strokeLinecap="round" />
    </svg>
  );
}
