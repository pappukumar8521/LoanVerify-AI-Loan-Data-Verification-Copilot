import React,{useEffect,useState} from 'react'
import {createRoot} from 'react-dom/client'
import axios from 'axios'
import './styles.css'

const API='http://localhost:8080/api'

function App(){
 const [dash,setDash]=useState({total:0,verified:0,exceptions:0,critical:0})
 const [loans,setLoans]=useState([])
 const [audits,setAudits]=useState([])
 const [selected,setSelected]=useState(null)
 const [ai,setAi]=useState('')
 const [message,setMessage]=useState('')
 const [tab,setTab]=useState('dashboard')
 const [file,setFile]=useState(null)
 const [form,setForm]=useState({})

 const refresh=async()=>{
   try{
    const [d,l,a]=await Promise.all([axios.get(API+'/dashboard'),axios.get(API+'/loans'),axios.get(API+'/audit-logs')])
    setDash(d.data);setLoans(l.data);setAudits(a.data)
   }catch(e){setMessage('Backend is not running. Start Spring Boot on port 8080.')}
 }
 useEffect(()=>{refresh()},[])

 const upload=async()=>{
   if(!file)return
   const fd=new FormData();fd.append('file',file)
   try{const r=await axios.post(API+'/loans/import',fd);setMessage(`${r.data.imported} loan records imported.`);await refresh()}
   catch(e){setMessage(e.response?.data?.message||'Upload failed. Check CSV format.')}
 }
 const openLoan=(l)=>{setSelected(l);setForm({...l});setAi('')}
 const explain=async()=>{
   if(!selected)return
   const r=await axios.post(API+`/loans/${selected.id}/ai-explanation`);setAi(r.data.explanation)
 }
 const resolve=async()=>{
   try{await axios.post(API+`/loans/${selected.id}/resolve`,{
     borrowerName:form.borrowerName,loanAmount:form.loanAmount,annualIncome:form.annualIncome,
     interestRate:form.interestRate,loanTermMonths:form.loanTermMonths,originationDate:form.originationDate
   });setMessage('Record resolved and hash regenerated.');setSelected(null);await refresh()}
   catch(e){setMessage('Could not resolve record.')}
 }

 return <div className="app">
  <aside>
   <div className="brand"><span className="logo">✓</span><div><b>LoanVerify</b><small>AI Copilot</small></div></div>
   <nav>
    <button className={tab==='dashboard'?'active':''} onClick={()=>setTab('dashboard')}>Dashboard</button>
    <button className={tab==='loans'?'active':''} onClick={()=>setTab('loans')}>Loan Records</button>
    <button className={tab==='audit'?'active':''} onClick={()=>setTab('audit')}>Audit Trail</button>
   </nav>
   <div className="role"><small>Current role</small><strong>REVIEWER</strong><span>● Online</span></div>
  </aside>
  <main>
   <header><div><h1>{tab==='dashboard'?'Verification Dashboard':tab==='loans'?'Loan Records':'Audit Trail'}</h1><p>Clean, verify and trace loan-level data.</p></div>
   <div className="upload"><input type="file" accept=".csv" onChange={e=>setFile(e.target.files[0])}/><button onClick={upload}>Import CSV</button></div></header>
   {message&&<div className="notice">{message}</div>}

   {tab==='dashboard'&&<section>
    <div className="cards">
     <Card label="Total Loans" value={dash.total} icon="▦"/>
     <Card label="Verified" value={dash.verified} icon="✓"/>
     <Card label="Exceptions" value={dash.exceptions} icon="!"/>
     <Card label="Missing-Field Issues" value={dash.critical} icon="⚠"/>
    </div>
    <div className="panel">
     <div className="panelHead"><div><h2>Exception Queue</h2><p>Records requiring human review</p></div><button onClick={()=>setTab('loans')}>View all</button></div>
     <LoanTable loans={loans.filter(x=>x.status==='EXCEPTION').slice(0,8)} onOpen={openLoan}/>
    </div>
   </section>}

   {tab==='loans'&&<section className="panel"><div className="panelHead"><div><h2>All Loan Records</h2><p>Normalized and validated records</p></div></div><LoanTable loans={loans} onOpen={openLoan}/></section>}

   {tab==='audit'&&<section className="panel"><div className="panelHead"><div><h2>Audit Trail</h2><p>Every review and correction is traceable</p></div></div>
    <table><thead><tr><th>Time</th><th>Loan</th><th>Action</th><th>Field</th><th>Old</th><th>New</th><th>Actor</th></tr></thead>
    <tbody>{audits.map(a=><tr key={a.id}><td>{fmt(a.timestamp)}</td><td>{a.loanId}</td><td><span className="pill">{a.action}</span></td><td>{a.fieldName}</td><td>{a.oldValue||'—'}</td><td>{a.newValue||'—'}</td><td>{a.actor}</td></tr>)}</tbody></table>
   </section>}

   {selected&&<div className="modalBg" onClick={()=>setSelected(null)}><div className="modal" onClick={e=>e.stopPropagation()}>
     <div className="modalHead"><div><h2>Review {selected.loanId}</h2><span className={selected.status==='VERIFIED'?'ok':'bad'}>{selected.status}</span></div><button className="close" onClick={()=>setSelected(null)}>×</button></div>
     <div className="issue">{selected.issues||'No active exceptions.'}</div>
     <div className="grid">{[
       ['borrowerName','Borrower Name'],['loanAmount','Loan Amount'],['annualIncome','Annual Income'],
       ['interestRate','Interest Rate %'],['loanTermMonths','Term (months)'],['originationDate','Origination Date']
     ].map(([k,l])=><label key={k}>{l}<input value={form[k]??''} onChange={e=>setForm({...form,[k]:e.target.value})}/></label>)}</div>
     <div className="aiBox"><div className="aiTitle">✦ AI Reviewer Assistant</div><p>{ai||'Ask the assistant to explain the detected exceptions and suggest a safe review action.'}</p><button onClick={explain}>AI Explain</button></div>
     {selected.status==='EXCEPTION'&&<button className="primary" onClick={resolve}>Save Correction & Verify</button>}
     <div className="hash"><small>SHA-256 record hash</small><code>{selected.recordHash}</code></div>
   </div></div>}
  </main>
 </div>
}

function Card({label,value,icon}){return <div className="card"><span className="cardIcon">{icon}</span><div><small>{label}</small><strong>{value}</strong></div></div>}
function LoanTable({loans,onOpen}){return <table><thead><tr><th>Loan ID</th><th>Borrower</th><th>Amount</th><th>Income</th><th>Rate</th><th>Status</th><th>Issues</th><th></th></tr></thead><tbody>
 {loans.map(l=><tr key={l.id}><td><b>{l.loanId}</b></td><td>{l.borrowerName||'—'}</td><td>{money(l.loanAmount)}</td><td>{money(l.annualIncome)}</td><td>{l.interestRate??'—'}%</td><td><span className={l.status==='VERIFIED'?'ok':'bad'}>{l.status}</span></td><td className="issues">{l.issues||'—'}</td><td><button className="link" onClick={()=>onOpen(l)}>Review</button></td></tr>)}
 {loans.length===0&&<tr><td colSpan="8" className="empty">No records yet. Import the sample CSV.</td></tr>}</tbody></table>}
function money(v){return v==null?'—':'₹'+Number(v).toLocaleString('en-IN')}
function fmt(v){return v?new Date(v).toLocaleString():'—'}
createRoot(document.getElementById('root')).render(<App/>)
