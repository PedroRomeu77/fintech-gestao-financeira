import type { ReactNode } from 'react';
import Layout from '../(components)/Layout';
import ProtectedRoute from '../(components)/ProtectedRoute';

// O nome do grupo não aparece na URL. Este layout é compartilhado pelas páginas privadas.
export default function LayoutAutenticado({ children }: Readonly<{ children: ReactNode }>) {
  return (
    <ProtectedRoute>
      <Layout>{children}</Layout>
    </ProtectedRoute>
  );
}
