import { useState } from 'react';
import { ArrowRight, Eye, EyeOff, UsersRound, Building2, ShieldCheck } from 'lucide-react';
import { api } from '../api';
import { Brand, ErrorMessage, Field } from '../components/ui';
export default function Login({ onLogin }) {
  const [email,setEmail]=useState('');
  const [password,setPassword]=useState('');
  const [show,setShow]=useState(false);
  const [busy,setBusy]=useState(false);
  const [error,setError]=useState('');
  async function submit(e){
    e.preventDefault();setBusy(true);setError('');
    try{onLogin(await api('/auth/login',{method:'POST',body:{email:email.trim(),password},anonymous:true}));}
    catch(e){setError(e.message);}finally{setBusy(false);}
  }
  return <main className="login-layout"><div className="login-panel"><Brand/><div className="login-form-wrap"><h1>Welcome back.</h1><p className="subtle">Sign in to your team workspace.</p><form className="stack" onSubmit={submit}>
    <ErrorMessage>{error}</ErrorMessage>
    <Field label="Work email"><input type="email" autoComplete="username" placeholder="you@company.com" value={email} onChange={e=>setEmail(e.target.value)} required/></Field>
    <Field label="Password"><div className="password-wrap"><input type={show?'text':'password'} autoComplete="current-password" placeholder="Enter your password" value={password} onChange={e=>setPassword(e.target.value)} required/><button type="button" className="icon-button" aria-label={show?'Hide password':'Show password'} onClick={()=>setShow(!show)}>{show?<EyeOff size={19}/>:<Eye size={19}/>}</button></div></Field>
    <button className="button primary full" disabled={busy}>{busy?'Signing in…':'Sign in'}<ArrowRight size={18}/></button>
  </form><p className="login-note">Need access? Contact your administrator.</p></div><small className="muted">Employee Management System · Shipul Roy</small></div>
  <aside className="login-art"><div className="art-top"><ShieldCheck size={19}/> Secure workspace</div><div className="art-content"><div className="art-visual"><div className="art-icon main"><UsersRound size={48}/></div><div className="art-icon floating"><Building2 size={28}/></div><div className="art-bars"><i/><i/><i/></div></div><h2>Good teams start with a clear picture.</h2><p>Organize your people, manage departments, and keep employee information in one place.</p></div><div className="art-footer">ROSTER &nbsp; / &nbsp; PEOPLE OPERATIONS</div></aside></main>;
}
