'use client';

import { AuthProvider } from './AuthProvider';
import ErrorBoundary from './ErrorBoundary';

// O contexto React permanece ativo durante a navegação entre as páginas do Next.
export default function Providers({ children }) {
  return (
    <ErrorBoundary>
      <AuthProvider>{children}</AuthProvider>
    </ErrorBoundary>
  );
}
