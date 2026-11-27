const subjects=['Java','DBMS','Python','Mathematics','Computer Networks'];
const $=id=>document.getElementById(id);
const dialog=$('student-dialog');
let students=[];
async function api(path,options={}){const response=await fetch(path,{headers:{'Content-Type':'application/json'},...options});const data=await response.json();if(!response.ok)throw new Error(data.error||'Something went wrong.');return data}
function render(){const query=$('search').value.trim().toLowerCase();const rows=students.filter(s=>s.name.toLowerCase().includes(query)||s.studentId.toLowerCase().includes(query));$('student-count').textContent=students.length;$('empty').style.display=rows.length?'none':'block';$('student-rows').innerHTML=rows.map(s=>`<tr><td><span class="student-name">${escapeHtml(s.name)}</span><span class="student-id">${escapeHtml(s.studentId)}</span></td>${subjects.map(sub=>`<td>${s.marks[sub]}</td>`).join('')}<td>${s.total}/500</td><td><b>${s.average.toFixed(1)}%</b></td><td><span class="grade">${s.grade}</span></td><td><span class="badge ${s.status==='Fail'?'fail':''}">${s.status}</span></td></tr>`).join('');updateReport()}
function updateReport(){api('/api/report').then(r=>{$('class-average').textContent=r.count?r.classAverage.toFixed(1)+'%':'—';$('high-average').textContent=r.highestAverage?r.highestAverage.average.toFixed(1)+'%':'—';$('high-name').textContent=r.highestAverage?r.highestAverage.name:'Top performer';$('low-average').textContent=r.lowestAverage?r.lowestAverage.average.toFixed(1)+'%':'—';$('low-name').textContent=r.lowestAverage?r.lowestAverage.name:'Needs support';$('highest-score').textContent=r.highestScore??'—';$('lowest-score').textContent=r.lowestScore??'—';$('subject-stats').innerHTML=r.subjects.map(s=>`<div class="subject"><b>${escapeHtml(s.subject)}</b><span>Highest <strong>${s.highest}</strong></span><span>Lowest <strong>${s.lowest}</strong></span></div>`).join('')}).catch(showError)}
function escapeHtml(value){return String(value).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]))}
function showError(error){$('form-error').textContent=error.message}
async function refresh(){try{students=await api('/api/students');render()}catch(e){$('empty').textContent=e.message}}
$('search').addEventListener('input',render);
$('open-add').addEventListener('click',()=>{ $('form-error').textContent='';$('student-form').reset();dialog.showModal() });
['close-dialog','cancel-dialog'].forEach(id=>$(id).addEventListener('click',()=>dialog.close()));
$('student-form').addEventListener('submit',async event=>{event.preventDefault();$('form-error').textContent='';const form=new FormData(event.currentTarget);const payload={name:form.get('name'),studentId:form.get('studentId'),marks:[0,1,2,3,4].map(i=>Number(form.get('m'+i)))};try{await api('/api/students',{method:'POST',body:JSON.stringify(payload)});dialog.close();await refresh()}catch(e){showError(e)}});
refresh();
