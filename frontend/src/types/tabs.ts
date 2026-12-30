import type { ReactNode } from 'react';

export type TabId = 'about' | 'rates' | 'cashback' | 'faq';

export interface TabItem {
  id: string;
  label: string;
  content: ReactNode;
}
