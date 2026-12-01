type ContextoRota = {
  params: Promise<{ caminho: string[] }>;
};

// O Next encaminha HTTP e JSON. Regras de negócio e Oracle continuam no Java.
async function encaminharParaJava(requisicao: Request, contexto: ContextoRota) {
  const { caminho } = await contexto.params;
  const enderecoBackend = process.env.BACKEND_URL || 'http://localhost:8080';
  const caminhoApi = caminho.map((segmento) => encodeURIComponent(segmento)).join('/');
  const destino = new URL(`/api/${caminhoApi}`, enderecoBackend);
  destino.search = new URL(requisicao.url).search;

  const cabecalhos = new Headers();

  // Comunicação entre servidores: o Origin do navegador não precisa seguir para o Java.
  for (const nome of ['Accept', 'Content-Type', 'Authorization']) {
    const valor = requisicao.headers.get(nome);

    if (valor) cabecalhos.set(nome, valor);
  }

  try {
    const respostaJava = await fetch(destino, {
      method: requisicao.method,
      headers: cabecalhos,
      credentials: 'omit',
      body: requisicao.method === 'GET' ? undefined : await requisicao.text(),
      cache: 'no-store',
      redirect: 'manual',
      signal: AbortSignal.timeout(15000),
    });

    if (!respostaJava.headers.get('Content-Type')?.includes('application/json')) {
      return Response.json(
        { mensagem: 'O back-end não retornou uma resposta JSON válida.' },
        { status: 502 },
      );
    }

    const dados: unknown = await respostaJava.json();
    const resposta = Response.json(dados, { status: respostaJava.status });
    resposta.headers.set('Cache-Control', 'no-store');

    const localizacao = respostaJava.headers.get('Location');

    if (localizacao) resposta.headers.set('Location', localizacao);

    return resposta;
  } catch {
    return Response.json(
      { mensagem: 'Não foi possível comunicar com o back-end. Verifique se o Java está iniciado.' },
      { status: 502 },
    );
  }
}

export {
  encaminharParaJava as GET,
  encaminharParaJava as POST,
  encaminharParaJava as PUT,
  encaminharParaJava as DELETE,
};
