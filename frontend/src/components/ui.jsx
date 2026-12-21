import { useEffect, useRef, useId, cloneElement } from 'react';
import { AlertCircle, Building2, CheckCircle2, X, UsersRound, LoaderCircle } from 'lucide-react';

export function Brand({ light = false }) {
  return <div className={'brand' + (light ? ' light' : '')}><div className="brand-mark"><UsersRound size={23}/></div><div>roster<span>.</span><small>PEOPLE MANAGEMENT</small></div></div>;
}
export function Avatar({ name = '', size = '' }) {
  const initials = name.split(/\s+/).filter(Boolean).slice(0, 2).map(n => n[0].toUpperCase()).join('');
  const colors = ['sage','blue','sand','lilac','rose'];
  const variant = colors[Array.from(name).reduce((n,c)=>n+c.charCodeAt(0),0)%colors.length];
  return <span className={'avatar '+variant+' '+size} aria-hidden="true">{initials || '?'}</span>;
}
export function Status({ value }) {
  const labels = { ACTIVE:'Active', ON_LEAVE:'On leave', INACTIVE:'Inactive' };
  return <span className={'status '+value.toLowerCase()}><i/>{labels[value] || value}</span>;
}
export function ErrorMessage({ children }) { return children ? <div className="error-banner" role="alert"><AlertCircle size={18}/><span>{children}</span></div> : null; }
export function Loading() { return <div className="empty"><LoaderCircle className="spin" size={25}/><span>Loading information…</span></div>; }
export function Empty({ title, children, icon: Icon = Building2 }) { return <div className="empty"><Icon size={30}/><strong>{title}</strong><span>{children}</span></div>; }
export function PageHeader({ title, description, children }) { return <div className="page-heading"><div><h1>{title}</h1><p>{description}</p></div><div className="page-actions">{children}</div></div>; }
export function Field({ label, error, children }) {
  const id=useId();
  const control=['input','select','textarea'].includes(children.type)
    ? cloneElement(children,{'aria-labelledby':id,'aria-describedby':error?id+'-error':undefined,'aria-invalid':Boolean(error)})
    : children;
  return <label className="field"><span id={id}>{label}</span>{control}{error && <small id={id+'-error'} role="alert" className="field-error">{error}</small>}</label>;
}
export function Dialog({ title, description, busy, onClose, children }) {
  const ref = useRef(null);
  useEffect(()=>{const dialog=ref.current; if(!dialog.open) dialog.showModal(); return ()=>{if(dialog.open)dialog.close();};},[]);
  return <dialog ref={ref} className="dialog" onCancel={e=>{e.preventDefault();if(!busy)onClose();}} aria-labelledby="dialog-title">
    <div className="dialog-head"><div><h2 id="dialog-title">{title}</h2>{description&&<p>{description}</p>}</div><button className="icon-button" type="button" aria-label="Close dialog" disabled={busy} onClick={onClose}><X size={20}/></button></div>
    {children}
  </dialog>;
}
export function Confirmation({ title, description, confirmLabel='Delete', onClose, onConfirm, busy, error }) {
  return <Dialog title={title} description={description} busy={busy} onClose={onClose}><ErrorMessage>{error}</ErrorMessage><div className="dialog-actions"><button className="button secondary" onClick={onClose} disabled={busy}>Cancel</button><button className="button danger" onClick={onConfirm} disabled={busy}>{busy?'Deleting…':confirmLabel}</button></div></Dialog>;
}
export function Toast({ message, onClose }) { return message ? <div className="toast" role="status"><CheckCircle2 size={20}/><span>{message}</span><button className="icon-button" onClick={onClose} aria-label="Dismiss notification"><X size={16}/></button></div> : null; }
