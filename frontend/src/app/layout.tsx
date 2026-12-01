import type { Metadata } from 'next';
import type { ReactNode } from 'react';
import Providers from './(components)/Providers';
import './globals.css';

export const metadata: Metadata = {
  title: 'Fintech | Suas finanças, com clareza',
  description: 'Organize suas receitas, despesas, contas e investimentos.',
};

export default function RootLayout({ children }: Readonly<{ children: ReactNode }>) {
  return (
    <html lang="pt-BR">
      <body>
        <Providers>{children}</Providers>
      </body>
    </html>
  );
}
