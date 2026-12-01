import type { Metadata } from 'next';
import Link from 'next/link';
import EstadoPagina from './(components)/EstadoPagina';

export const metadata: Metadata = {
  title: 'Página não encontrada | Fintech',
};

export default function PaginaNaoEncontrada() {
  return (
    <EstadoPagina
      codigo="404"
      titulo="Página não encontrada"
      descricao="Esse caminho não existe. Confira o endereço ou volte para o início para continuar organizando suas finanças."
    >
      <Link href="/" className="primary">
        Voltar ao início
      </Link>
    </EstadoPagina>
  );
}
