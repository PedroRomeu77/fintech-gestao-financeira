'use client';

import EstadoPagina from './(components)/EstadoPagina';

type PaginaErroProps = {
  error: Error & { digest?: string };
  reset: () => void;
};

export default function PaginaErro({ reset: tentarNovamente }: PaginaErroProps) {
  return (
    <EstadoPagina
      titulo="Não foi possível abrir esta página."
      descricao="Tente novamente para continuar."
    >
      <button type="button" className="primary" onClick={tentarNovamente}>
        Tentar novamente
      </button>
    </EstadoPagina>
  );
}
