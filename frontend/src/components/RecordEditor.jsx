import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Dialog, ErrorMessage, Field } from './ui';
import { api } from '../api';

function today(){const d=new Date();return [d.getFullYear(),String(d.getMonth()+1).padStart(2,'0'),String(d.getDate()).padStart(2,'0')].join('-');}

export function EmployeeEditor({employee,departments,onClose,onSaved}){
  const [form,setForm]=useState(employee?{name:employee.name,email:employee.email,departmentId:String(employee.departmentId),jobTitle:employee.jobTitle,status:employee.status,hireDate:employee.hireDate}:{name:'',email:'',departmentId:departments[0]?String(departments[0].id):'',jobTitle:'',status:'ACTIVE',hireDate:today()});
  const [busy,setBusy]=useState(false),[error,setError]=useState(''),[fields,setFields]=useState({});
  function change(e){setForm(f=>({...f,[e.target.name]:e.target.value}));}
  async function submit(e){
    e.preventDefault();setBusy(true);setError('');setFields({});
    try{await api('/employees'+(employee?'/'+employee.id:''),{method:employee?'PUT':'POST',body:{...form,departmentId:Number(form.departmentId)}});onSaved(employee?'Employee updated.':'Employee added.');}
    catch(e){setError(e.message);setFields(e.fields||{});}finally{setBusy(false);}
  }
  return <Dialog title={employee?'Edit employee':'Add employee'} description="Enter the employee's work information." busy={busy} onClose={onClose}>
    {!departments.length?<><ErrorMessage>Create a department before adding an employee.</ErrorMessage><div className="dialog-actions"><Link to="/departments" onClick={onClose} className="button primary">Go to departments</Link></div></>:<form className="stack" onSubmit={submit}>
      <ErrorMessage>{error}</ErrorMessage><Field label="Full name" error={fields.name}><input name="name" placeholder="e.g. Ayesha Rahman" required maxLength={100} value={form.name} onChange={change}/></Field>
      <Field label="Work email" error={fields.email}><input name="email" placeholder="name@company.com" type="email" required maxLength={254} value={form.email} onChange={change}/></Field>
      <div className="form-grid"><Field label="Department" error={fields.departmentId}><select name="departmentId" required value={form.departmentId} onChange={change}>{departments.map(d=><option key={d.id} value={d.id}>{d.name}</option>)}</select></Field><Field label="Job title" error={fields.jobTitle}><input name="jobTitle" placeholder="Software engineer" required maxLength={100} value={form.jobTitle} onChange={change}/></Field></div>
      <div className="form-grid"><Field label="Employment status" error={fields.status}><select name="status" value={form.status} onChange={change}><option value="ACTIVE">Active</option><option value="ON_LEAVE">On leave</option><option value="INACTIVE">Inactive</option></select></Field><Field label="Hire date" error={fields.hireDate}><input name="hireDate" type="date" required max={today()} value={form.hireDate} onChange={change}/></Field></div>
      <div className="dialog-actions"><button type="button" className="button secondary" onClick={onClose} disabled={busy}>Cancel</button><button className="button primary" disabled={busy}>{busy?'Saving…':employee?'Save changes':'Add employee'}</button></div>
    </form>}
  </Dialog>;
}

export function DepartmentEditor({department,onClose,onSaved}){
  const [name,setName]=useState(department?.name||''),[busy,setBusy]=useState(false),[error,setError]=useState(''),[fields,setFields]=useState({});
  async function submit(e){e.preventDefault();setBusy(true);setError('');setFields({});try{await api('/departments'+(department?'/'+department.id:''),{method:department?'PUT':'POST',body:{name}});onSaved(department?'Department updated.':'Department created.');}catch(e){setError(e.message);setFields(e.fields||{});}finally{setBusy(false);}}
  return <Dialog title={department?'Edit department':'Add department'} description="Give your organizational unit a unique name." busy={busy} onClose={onClose}><form className="stack" onSubmit={submit}><ErrorMessage>{error}</ErrorMessage><Field label="Department name" error={fields.name}><input required maxLength={100} value={name} onChange={e=>setName(e.target.value)} placeholder="e.g. Engineering"/></Field><div className="dialog-actions"><button type="button" className="button secondary" disabled={busy} onClick={onClose}>Cancel</button><button className="button primary" disabled={busy}>{busy?'Saving…':department?'Save changes':'Add department'}</button></div></form></Dialog>;
}
