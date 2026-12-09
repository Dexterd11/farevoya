import type { Metadata } from 'next';
import './globals.css';

export const metadata: Metadata = {
  title: 'Farevoya',
  description: 'Farevoya flight search and deal discovery'
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="en">
      <body>{children}</body>
    </html>
  );
}
