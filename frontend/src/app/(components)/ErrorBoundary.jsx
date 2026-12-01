'use client';

import { Component } from 'react';

export default class ErrorBoundary extends Component {
  state = { erro: false };
  static getDerivedStateFromError() {
    return { erro: true };
  }
  render() {
    return this.state.erro ? (
      <div className="not-found">
        <h1>Algo saiu do esperado.</h1>
        <p>Recarregue a página para tentar novamente.</p>
        <button className="primary" onClick={() => window.location.reload()}>
          Recarregar
        </button>
      </div>
    ) : (
      this.props.children
    );
  }
}
