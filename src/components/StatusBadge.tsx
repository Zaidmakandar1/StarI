type Status = `Confirmed` | `Shipped` | `Delivered`;

type StatusBadgeProps = {
  status?: Status;
};

export default function StatusBadge({ status = `Confirmed` }: StatusBadgeProps) {
  const styles: Record<Status, { bg: string; color: string }> = {
    Confirmed: { bg: `var(--status-confirmed)`, color: `#d4f5ee` },
    Shipped: { bg: `var(--status-shipped)`, color: `#c8d4f5` },
    Delivered: { bg: `var(--status-delivered)`, color: `#c8dff5` },
  };

  const s = styles[status] || styles.Confirmed;

  return (
    <span
      data-cmp="StatusBadge"
      className="inline-flex items-center px-2.5 py-0.5 rounded-full text-[11px] font-semibold"
      style={{ background: s.bg, color: s.color }}
    >
      {status}
    </span>
  );
}
