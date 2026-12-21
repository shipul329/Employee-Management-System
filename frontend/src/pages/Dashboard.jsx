import { UsersRound, Building2, UserCheck, CalendarDays, ArrowUpRight, Plus } from 'lucide-react';
import { Link } from 'react-router-dom';
import { Avatar, Status, PageHeader, Empty } from '../components/ui';

export default function Dashboard({ employees, departments, admin, openEmployee }) {
  const active=employees.filter(e=>e.status==='ACTIVE').length;
  const onLeave=employees.filter(e=>e.status==='ON_LEAVE').length;
  const inactive=employees.length-active-onLeave;
  const total=employees.length;
  const recent=[...employees].sort((a,b)=>b.id-a.id).slice(0,5);
  const metrics=[{label:'Total employees',value:total,icon:UsersRound,style:'sage',note:'All employee records'},{label:'Active employees',value:active,icon:UserCheck,style:'blue',note:total?Math.round(active/total*100)+'% of workforce':'No employees yet'},{label:'Departments',value:departments.length,icon:Building2,style:'sand',note:'Organizational units'},{label:'On leave',value:onLeave,icon:CalendarDays,style:'lilac',note:inactive+' inactive employees'}];
  return <>
    <PageHeader title="Overview" description="An at-a-glance look at your workforce.">{admin&&<button className="button primary" onClick={()=>openEmployee()}><Plus size={18}/> Add employee</button>}</PageHeader>
    <div className="metrics">{metrics.map(({label,value,icon:Icon,style,note})=><section className="metric" key={label}><div className="metric-top"><span>{label}</span><span className={'metric-icon '+style}><Icon size={20}/></span></div><strong>{value}</strong><small>{note}</small></section>)}</div>
    <div className="dashboard-grid"><section className="panel"><div className="panel-head"><div><h2>Employees by department</h2><p>Headcount across your organization</p></div><Link className="text-link" to="/departments">Departments <ArrowUpRight size={15}/></Link></div><div className="department-bars">
      {!departments.length?<Empty title="No departments yet">Create a department to get started.</Empty>:departments.slice().sort((a,b)=>b.employeeCount-a.employeeCount).map(d=><div className="bar-group" key={d.id}><div><span>{d.name}</span><strong>{d.employeeCount}</strong></div><div className="bar-track"><div style={{width:(total?d.employeeCount/total*100:0)+'%'}}/></div></div>)}
    </div></section>
    <section className="panel"><div className="panel-head"><div><h2>Employee status</h2><p>Current workforce composition</p></div></div><div className="status-chart"><div className="donut" role="img" aria-label={active+' active, '+onLeave+' on leave, '+inactive+' inactive'} style={{background:total?'conic-gradient(#437c68 0 '+active/total*100+'%, #dfad58 '+active/total*100+'% '+(active+onLeave)/total*100+'%, #c9d2ce '+(active+onLeave)/total*100+'% 100%)':'#e9eeeb'}}><div><strong>{total}</strong><small>Employees</small></div></div><div className="legend">{[['Active',active,'#437c68'],['On leave',onLeave,'#dfad58'],['Inactive',inactive,'#c9d2ce']].map(([label,n,color])=><div key={label}><i style={{background:color}}/><span>{label}</span><strong>{n}</strong></div>)}</div></div></section></div>
    <section className="panel"><div className="panel-head"><div><h2>Recently added employees</h2><p>Latest records in the employee directory</p></div><Link className="text-link" to="/employees">View all <ArrowUpRight size={15}/></Link></div>
      {recent.length?<div className="table-scroll"><table><thead><tr><th>Employee</th><th>Department</th><th>Job title</th><th>Status</th></tr></thead><tbody>{recent.map(e=><tr key={e.id}><td><div className="person"><Avatar name={e.name}/><div><strong>{e.name}</strong><small>{e.email}</small></div></div></td><td>{e.departmentName}</td><td>{e.jobTitle}</td><td><Status value={e.status}/></td></tr>)}</tbody></table></div>:<Empty title="No employees available">Add your first employee to see them here.</Empty>}
    </section>
  </>;
}
