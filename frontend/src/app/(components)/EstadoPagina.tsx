import type { ReactNode } from 'react';

type EstadoPaginaProps = {
  codigo?: string;
  titulo: string;
  descricao: string;
  children: ReactNode;
};

// As props tipadas documentam o que as páginas de erro precisam informar.
export default function EstadoPagina({ codigo, titulo, descricao, children }: EstadoPaginaProps) {
  return (
    <main className="tw:flex tw:min-h-screen tw:flex-col tw:items-center tw:justify-center tw:px-6 tw:py-12 tw:text-center">
      {codigo && (
        <span className="tw:text-8xl tw:font-bold tw:text-[#bad19e] tw:sm:text-9xl">{codigo}</span>
      )}

      <h1 className="tw:text-2xl tw:sm:text-3xl">{titulo}</h1>

      <p className="tw:max-w-md tw:leading-relaxed">{descricao}</p>

      <div className="tw:mt-5">{children}</div>
    </main>
  );
}
