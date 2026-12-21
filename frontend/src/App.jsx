import { useCallback, useEffect, useState } from 'react';
import { Navigate, NavLink, Route, Routes, useLocation } from 'react-router-dom';
import { LayoutDashboard, UsersRound, Building2, ShieldCheck, LogOut, Menu, X, RefreshCw } from 'lucide-react';
import { api, tokenStore } from './api';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import Employees from './pages/Employees';
import Departments from './pages/Departments';
import Accounts from './pages/Accounts';
import { Brand, Avatar, ErrorMessage, Loading, Confirmation, Toast } from './components/ui';
import { EmployeeEditor, DepartmentEditor } from './components/RecordEditor';

function Workspace({user,onLogout}){
  const admin=user.role==='ADMIN';
  const [employees,setEmployees]=useState([]),[departments,setDepartments]=useState([]),[loading,setLoading]=useState(true),[error,setError]=useState('');
  const [hasLoaded,setHasLoaded]=useState(false);
  const [modal,setModal]=useState(null),[busy,setBusy]=useState(false),[deleteError,setDeleteError]=useState(''),[toast,setToast]=useState('');
  const [mobile,setMobile]=useState(false);
  const location=useLocation();
  const refresh=useCallback(async(signal)=>{
    setLoading(true);setError('');
    try{const [e,d]=await Promise.all([api('/employees',{signal}),api('/departments',{signal})]);setEmployees(e);setDepartments(d);setHasLoaded(true);}
    catch(e){if(e.name!=='AbortError')setError(e.message);}
    finally{if(!signal?.aborted)setLoading(false);}
  },[]);
  useEffect(()=>{const ctrl=new AbortController();refresh(ctrl.signal);return()=>ctrl.abort();},[refresh]);
  useEffect(()=>{setMobile(false);},[location.pathname]);
  useEffect(()=>{if(!toast)return;const timer=setTimeout(()=>setToast(''),4500);return()=>clearTimeout(timer);},[toast]);
  const openEmployee=employee=>setModal({type:'employee',record:employee});
  const openDepartment=department=>setModal({type:'department',record:department});
  const openDelete=(type,record)=>{setDeleteError('');setModal({type:'delete',entity:type,record});};
  const close=()=>setModal(null);
  const saved=message=>{close();setToast(message);refresh();};
  async function confirmDelete(){setBusy(true);setDeleteError('');try{await api('/'+modal.entity+'s/'+modal.record.id,{method:'DELETE'});saved(modal.entity==='employee'?'Employee deleted.':'Department deleted.');}catch(e){setDeleteError(e.message);}finally{setBusy(false);}}
  const props={employees,departments,admin,openEmployee,openDepartment,openDelete};
  const links=[['/','Overview',LayoutDashboard],['/employees','Employees',UsersRound],['/departments','Departments',Building2],...(admin?[['/accounts','User accounts',ShieldCheck]]:[])];
  const pageName=links.find(([path])=>path===location.pathname)?.[1]||'Overview';
  return <div className="workspace">
    {mobile&&<button className="overlay" aria-label="Close navigation" onClick={()=>setMobile(false)}/>}
    <aside className={'sidebar '+(mobile?'open':'')}><Brand light/><nav aria-label="Main menu"><div className="nav-label">WORKSPACE</div>{links.map(([path,label,Icon])=><NavLink end={path==='/'} key={path} to={path} className={({isActive})=>'nav-link '+(isActive?'selected':'')}><Icon size={19}/>{label}</NavLink>)}</nav><div className="sidebar-bottom"><div className="sidebar-account"><Avatar name={user.name}/><div><strong>{user.name}</strong><small>{admin?'Administrator':'Viewer'}</small></div></div><button className="nav-link signout" onClick={onLogout}><LogOut size={19}/> Sign out</button></div></aside>
    <main className="workspace-main"><header className="topbar"><div className="topbar-left"><button className="icon-button mobile-menu" aria-label="Open navigation" onClick={()=>setMobile(!mobile)}>{mobile?<X size={23}/>:<Menu size={23}/>}</button><span>Workspace</span><span className="breadcrumb-slash">/</span><strong>{pageName}</strong></div><div className="topbar-right"><button className="icon-button refresh" disabled={loading} onClick={()=>refresh()} title="Refresh directory" aria-label="Refresh directory"><RefreshCw size={19}/></button><div className="topbar-divider"/><Avatar name={user.name} size="small"/><span>{user.name}</span></div></header>
    <div className="content">
    {loading&&!hasLoaded?<section className="panel"><Loading/></section>:error?<section className="panel panel-body"><ErrorMessage>{error}</ErrorMessage><button className="button secondary" onClick={()=>refresh()}>Retry</button></section>:<Routes><Route path="/" element={<Dashboard {...props}/>}/><Route path="/employees" element={<Employees {...props}/>}/><Route path="/departments" element={<Departments {...props}/>}/><Route path="/accounts" element={admin?<Accounts notify={setToast}/>:<Navigate to="/" replace/>}/><Route path="*" element={<Navigate to="/" replace/>}/></Routes>}
    </div></main>
    {modal?.type==='employee'&&admin&&<EmployeeEditor employee={modal.record} departments={departments} onClose={close} onSaved={saved}/>}
    {modal?.type==='department'&&admin&&<DepartmentEditor department={modal.record} onClose={close} onSaved={saved}/>}
    {modal?.type==='delete'&&admin&&<Confirmation title={'Delete '+modal.entity+'?'} description={'Are you sure you want to delete '+modal.record.name+'? This action cannot be undone.'} busy={busy} error={deleteError} onClose={close} onConfirm={confirmDelete}/>}
    <Toast message={toast} onClose={()=>setToast('')}/>
  </div>;
}
export default function App(){
  const [user,setUser]=useState(null),[checking,setChecking]=useState(Boolean(tokenStore.get()));
  const [sessionError,setSessionError]=useState('');
  const logout=useCallback(()=>{tokenStore.clear();setUser(null);setChecking(false);setSessionError('');},[]);
  useEffect(()=>{window.addEventListener('ems:unauthorized',logout);return()=>window.removeEventListener('ems:unauthorized',logout);},[logout]);
  useEffect(()=>{
    if(!tokenStore.get()){setChecking(false);return;}
    const controller=new AbortController();
    api('/auth/me',{signal:controller.signal}).then(setUser).catch(e=>{if(e.name!=='AbortError'){if(e.status===401)logout();else setSessionError(e.message);}}).finally(()=>{if(!controller.signal.aborted)setChecking(false);});
    return ()=>controller.abort();
  },[logout]);
  function login(result){tokenStore.set(result.token);setUser(result.user);setSessionError('');}
  if(checking)return <Loading/>;
  if(sessionError)return <main className="session-error"><ErrorMessage>{sessionError}</ErrorMessage><button className="button primary" onClick={()=>window.location.reload()}>Try again</button><button className="button secondary" onClick={logout}>Sign out</button></main>;
  if(!user)return <Login onLogin={login}/>;
  return <Workspace user={user} onLogout={logout}/>;
}
