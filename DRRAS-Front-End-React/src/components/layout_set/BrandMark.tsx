export default function BrandMark({ className = "h-9 w-9" }: { className?: string }) {
  return (
    <img
      src="/images/drras-logo.png"
      alt=""
      className={`${className} object-contain`}
      aria-hidden="true"
    />
  );
}
