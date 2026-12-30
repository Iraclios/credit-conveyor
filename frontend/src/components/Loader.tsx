import './Loader.scss';

interface LoaderProps {
  size?: number;
  label?: string;
  className?: string;
}

const VIEW = 70;
const RADIUS = 34;
const CIRCUMFERENCE = 2 * Math.PI * RADIUS;
const ARC_SHARE = 0.59;

export const Loader = ({ size = VIEW, label = 'Loading', className = '' }: LoaderProps) => {
  const strokeWidth = (Math.max(2, size / 35) * VIEW) / size;
  const common = { cx: 35, cy: 35, r: RADIUS, fill: 'none', strokeWidth };

  return (
    <svg
      className={`loader ${className}`.trim()}
      width={size}
      height={size}
      viewBox={`0 0 ${VIEW} ${VIEW}`}
      role="status"
      aria-label={label}
    >
      <circle className="loader__track" {...common} />
      <circle
        className="loader__arc"
        {...common}
        strokeDasharray={`${CIRCUMFERENCE * ARC_SHARE} ${CIRCUMFERENCE}`}
        transform="rotate(-38 35 35)"
      />
    </svg>
  );
};
