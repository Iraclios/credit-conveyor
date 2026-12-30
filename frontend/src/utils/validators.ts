import { isAdult } from './date';

export const LATIN_NAME = /^[A-Za-z]+(?:[ '-][A-Za-z]+)*$/;
export const EMAIL = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
export const FOUR_DIGITS = /^\d{4}$/;
export const SIX_DIGITS = /^\d{6}$/;

export const validateBirthdate = (value: string) => isAdult(value) || 'Incorrect date of birth';
