export const formatDate = (raw: string) => {
  const d = raw.replace(/\D/g, '').slice(0, 8);
  return [d.slice(0, 2), d.slice(2, 4), d.slice(4)].filter(Boolean).join('-');
};

export const isAdult = (value: string) => {
  const match = /^(\d{2})-(\d{2})-(\d{4})$/.exec(value);
  if (!match) return false;
  const [day, month, year] = match.slice(1).map(Number);
  const date = new Date(year, month - 1, day);
  const limit = new Date();
  limit.setFullYear(limit.getFullYear() - 18);
  const isReal = date.getDate() === day && date.getMonth() === month - 1;
  return isReal && year >= 1900 && date <= limit;
};
