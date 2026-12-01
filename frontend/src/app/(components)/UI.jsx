'use client';

import { useEffect, useRef } from 'react';
import Icon from './Icon';

export function Field({ label, children, ...props }) {
  return (
    <label className="field">
      <span>{label}</span>
      {children || <input {...props} />}
    </label>
  );
}

export function Notice({ error, children }) {
  return children ? (
    <div className={`notice ${error ? 'error' : 'success'}`} role={error ? 'alert' : 'status'}>
      {children}
    </div>
  ) : null;
}

export function PageHeader({ eyebrow = 'SEU ESPAÇO FINANCEIRO', title, description, children }) {
  return (
    <header className="page-header">
      <div>
        <div className="eyebrow">{eyebrow}</div>
        <h1>{title}</h1>
        <p>{description}</p>
      </div>
      {children}
    </header>
  );
}

export function Empty({ title = 'Tudo pronto para começar', children }) {
  return (
    <div className="empty">
      <span className="empty-icon">
        <Icon name="wallet" size={28} />
      </span>
      <h3>{title}</h3>
      <p>{children}</p>
    </div>
  );
}

export function Loading() {
  return (
    <div className="loading" role="status">
      Carregando suas informações…
    </div>
  );
}

export function Modal({ title, onClose, children }) {
  const referenciaDialogo = useRef(null);
  useEffect(() => {
    const janelaDialogo = referenciaDialogo.current;
    janelaDialogo.showModal();

    return () => janelaDialogo.close();
  }, []);

  return (
    <dialog
      ref={referenciaDialogo}
      onCancel={(evento) => {
        evento.preventDefault();
        onClose();
      }}
      onClick={(evento) => {
        if (evento.target === referenciaDialogo.current) onClose();
      }}
      aria-labelledby="modal-title"
    >
      <div className="modal-head">
        <h2 id="modal-title">{title}</h2>
        <button type="button" className="close" onClick={onClose} aria-label="Fechar">
          ×
        </button>
      </div>
      {children}
    </dialog>
  );
}

export function DeleteDialog({ name, busy: salvando, error, onCancel, onConfirm }) {
  return (
    <Modal title="Excluir registro?" onClose={() => !salvando && onCancel()}>
      <p>
        Você está excluindo <strong>{name}</strong>. Esta ação não pode ser desfeita.
      </p>
      <Notice error>{error}</Notice>
      <div className="form-actions">
        <button type="button" className="secondary" disabled={salvando} onClick={onCancel}>
          Cancelar
        </button>
        <button type="button" className="danger" disabled={salvando} onClick={onConfirm}>
          {salvando ? 'Excluindo…' : 'Confirmar exclusão'}
        </button>
      </div>
    </Modal>
  );
}
