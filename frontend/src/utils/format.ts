export const formatNumber = (n: number) => new Intl.NumberFormat('ru-RU').format(n);

export const onlyDigits = (value: string) => value.replace(/\D/g, '');
