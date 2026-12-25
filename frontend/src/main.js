import { validateRecord, deletionBlocker, createRecord, updateRecord } from './domain.js';

const NAV = [
  ['Visão geral','⌂'],['Propriedades','▦'],['Talhões','▧'],
  ['Culturas','♧'],['Safras','⌁'],['Estoque','▤'],
  ['Financeiro','R$'],['Máquinas','⚙'],['Mapas','⌖'],['Relatórios','▥']
];
const STORAGE_KEY = 'agromanager-br.local.v1';
const emptyDB = () => ({properties:[],plots:[],crops:[],seasons:[]});
const state = {page:'Visão geral', modal:null, editingId:null, db:loadDB(), toast:''};

function loadDB(){
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if(!raw) return emptyDB();
    const parsed = JSON.parse(raw);
    return {...emptyDB(),...parsed};
  } catch(error) {
    console.error('Falha ao ler dados locais:',error);
    return emptyDB();
  }
}
function saveDB(){
  try { localStorage.setItem(STORAGE_KEY,JSON.stringify(state.db)); return true; }
  catch(error){ console.error(error); notify('Não foi possível salvar. Verifique o espaço do navegador.'); return false; }
}
function uid(){ return crypto.randomUUID ? crypto.randomUUID() : 'id-'+Date.now()+'-'+Math.random().toString(16).slice(2); }
function esc(value=''){ return String(value).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c])); }
function number(value){ return Number(value||0).toLocaleString('pt-BR',{maximumFractionDigits:2}); }
function notify(message){ state.toast=message; render(); setTimeout(()=>{state.toast='';render();},2600); }
function collectionFor(page){
  return ({'Propriedades':'properties','Talhões':'plots','Culturas':'crops','Safras':'seasons'})[page];
}
function propertyName(id){ return state.db.properties.find(x=>x.id===id)?.name || 'Propriedade removida'; }
function cropName(id){ return state.db.crops.find(x=>x.id===id)?.name || 'Cultura removida'; }

function render(){
  const app=document.querySelector('#app');
  app.innerHTML=`
    <aside class="sidebar">
      <div class="brand"><div class="brand-mark">A</div><div><strong>AgroManager</strong><small>BR · Gestão rural</small></div></div>
      <div class="workspace-label">GESTÃO DA FAZENDA</div>
      <nav>${NAV.map(([name,icon])=>`<button class="nav-item ${state.page===name?'active':''}" data-page="${name}"><span class="nav-icon">${icon}</span>${name}</button>`).join('')}</nav>
      <div class="sidebar-bottom"><span class="status-dot"></span> Dados salvos neste navegador</div>
    </aside>
    <main class="main">
      <header class="topbar"><div class="breadcrumb">AgroManager BR <span>/</span> ${esc(state.page)}</div><div class="user-area"><span class="online-dot"></span><span>Ambiente local</span><div class="avatar">BR</div></div></header>
      <section class="content">${pageContent()}</section>
    </main>
    ${state.modal?modalContent():''}
    ${state.toast?`<div class="toast">${esc(state.toast)}</div>`:''}
  `;
  app.querySelectorAll('[data-page]').forEach(b=>b.addEventListener('click',()=>{state.page=b.dataset.page;state.modal=null;render();}));
  app.querySelectorAll('[data-create]').forEach(b=>b.addEventListener('click',()=>openModal(b.dataset.create)));
  app.querySelectorAll('[data-edit]').forEach(b=>b.addEventListener('click',()=>openModal(b.dataset.edit,b.dataset.id)));
  app.querySelectorAll('[data-delete]').forEach(b=>b.addEventListener('click',()=>removeRecord(b.dataset.delete,b.dataset.id)));
  const form=app.querySelector('#record-form');
  if(form) form.addEventListener('submit',submitForm);
  const close=app.querySelectorAll('[data-close]');
  close.forEach(b=>b.addEventListener('click',event=>{
    if(b.classList.contains('modal-backdrop') && event.target!==b) return;
    state.modal=null;render();
  }));
}
function pageContent(){
  if(state.page==='Visão geral') return dashboard();
  const key=collectionFor(state.page);
  if(key) return listPage(key);
  return `<div class="page-heading"><div><p class="eyebrow">MÓDULO EM PREPARAÇÃO</p><h1>${esc(state.page)}</h1><p class="subtitle">Este módulo será desenvolvido nas próximas etapas.</p></div></div><div class="notice"><span class="notice-icon">i</span><div><strong>Módulo ainda não implementado</strong><p>Os cadastros de propriedades, talhões, culturas e safras já estão disponíveis localmente.</p></div></div>`;
}
function dashboard(){
  const area=state.db.plots.reduce((s,x)=>s+Number(x.area||0),0);
  const active=state.db.seasons.filter(x=>x.status==='Ativa').length;
  return `
  <div class="page-heading"><div><p class="eyebrow">PAINEL DE CONTROLE</p><h1>Visão geral</h1><p class="subtitle">Resumo cadastral da operação agrícola.</p></div><button class="primary-button" data-create="properties">＋ Nova propriedade</button></div>
  <div class="notice"><span class="notice-icon">i</span><div><strong>Modo local de desenvolvimento</strong><p>Os registros são armazenados neste navegador. A conexão com o farmOS ainda não foi configurada.</p></div></div>
  <div class="metrics">
    ${metric('Propriedades',state.db.properties.length,'Cadastros realizados','green','⌂')}
    ${metric('Área em talhões',number(area)+' ha','Soma das áreas cadastradas','lime','▧')}
    ${metric('Culturas',state.db.crops.length,'Culturas cadastradas','amber','♧')}
    ${metric('Safras ativas',active,'Em acompanhamento','blue','◷')}
  </div>
  <div class="lower-grid">
    <article class="panel"><div class="panel-heading"><div><h2>Propriedades recentes</h2><p>Cadastros locais</p></div><button class="text-button" data-page="Propriedades">Ver propriedades</button></div>
    ${state.db.properties.length?'<div class="simple-list">'+state.db.properties.slice(-5).reverse().map(p=>`<div><span class="list-symbol">⌂</span><div><strong>${esc(p.name)}</strong><small>${esc(p.city||'Local não informado')} · ${number(p.area)} ha</small></div></div>`).join('')+'</div>':emptyState('Nenhuma propriedade cadastrada','Cadastre a primeira propriedade para começar.')}
    </article>
    <article class="panel"><div class="panel-heading"><div><h2>Atalhos</h2><p>Cadastros fundamentais</p></div></div><div class="quick-actions">
      <button data-create="properties"><span>⌂</span><div><strong>Nova propriedade</strong><small>Dados e localização</small></div><b>›</b></button>
      <button data-create="plots"><span>▧</span><div><strong>Novo talhão</strong><small>Área vinculada à propriedade</small></div><b>›</b></button>
      <button data-create="seasons"><span>♧</span><div><strong>Nova safra</strong><small>Cultura e período</small></div><b>›</b></button>
    </div></article>
  </div><footer>AgroManager BR <span>Versão 0.2.0 · Cadastros locais</span></footer>`;
}
function metric(label,value,caption,color,icon){return `<article class="metric-card"><div class="metric-top"><span>${label}</span><span class="metric-icon ${color}">${icon}</span></div><strong>${value}</strong><small>${caption}</small></article>`;}
function emptyState(title,desc){return `<div class="empty-state"><div class="empty-icon">▤</div><strong>${title}</strong><p>${desc}</p></div>`;}
const CONFIG={
 properties:{title:'Propriedades',singular:'Propriedade',description:'Cadastre fazendas, sítios e unidades produtivas.',fields:[
  ['name','Nome da propriedade','text',true],['registration','Inscrição/identificação','text',false],['city','Município','text',false],['state','UF','text',false],['area','Área total (ha)','number',false],['notes','Observações','textarea',false]
 ]},
 plots:{title:'Talhões',singular:'Talhão',description:'Organize as áreas de cultivo vinculadas a cada propriedade.',fields:[
  ['name','Nome ou código do talhão','text',true],['propertyId','Propriedade','property',true],['area','Área (ha)','number',true],['soil','Tipo de solo','text',false],['notes','Observações','textarea',false]
 ]},
 crops:{title:'Culturas',singular:'Cultura',description:'Mantenha o catálogo de culturas e variedades utilizadas.',fields:[
  ['name','Nome da cultura','text',true],['cultivar','Variedade / cultivar','text',false],['cycleDays','Ciclo estimado (dias)','number',false],['notes','Observações','textarea',false]
 ]},
 seasons:{title:'Safras',singular:'Safra',description:'Planeje ciclos produtivos por propriedade, cultura e área.',fields:[
  ['name','Identificação da safra','text',true],['propertyId','Propriedade','property',true],['cropId','Cultura','crop',true],['startDate','Início previsto','date',false],['endDate','Fim previsto','date',false],['area','Área planejada (ha)','number',true],['status','Situação','status',true],['notes','Observações','textarea',false]
 ]}
};
function listPage(key){
 const cfg=CONFIG[key],rows=state.db[key];
 return `<div class="page-heading"><div><p class="eyebrow">CADASTRO AGRÍCOLA</p><h1>${cfg.title}</h1><p class="subtitle">${cfg.description}</p></div><button class="primary-button" data-create="${key}">＋ Nova ${cfg.singular.toLowerCase()}</button></div>
 <div class="table-panel"><div class="table-toolbar"><div><strong>${rows.length} registro(s)</strong><small>Dados armazenados localmente neste navegador</small></div><button class="secondary-button" id="export-data">Exportar dados JSON</button></div>
 ${rows.length?tableFor(key,rows):emptyState('Nenhum registro encontrado','Use o botão “Nova '+cfg.singular.toLowerCase()+'” para iniciar o cadastro.')}
 </div><footer>AgroManager BR <span>Versão 0.2.0 · ${cfg.title}</span></footer>`;
}
function tableFor(key,rows){
 const cols={
  properties:[['name','Nome'],['city','Município'],['state','UF'],['area','Área (ha)']],
  plots:[['name','Talhão'],['propertyId','Propriedade'],['area','Área (ha)'],['soil','Solo']],
  crops:[['name','Cultura'],['cultivar','Variedade'],['cycleDays','Ciclo (dias)']],
  seasons:[['name','Safra'],['propertyId','Propriedade'],['cropId','Cultura'],['area','Área (ha)'],['status','Situação']]
 }[key];
 return `<div class="table-scroll"><table><thead><tr>${cols.map(c=>'<th>'+c[1]+'</th>').join('')}<th>Ações</th></tr></thead><tbody>${rows.map(row=>'<tr>'+cols.map(([field])=>'<td>'+cellValue(key,field,row[field])+'</td>').join('')+`<td><div class="row-actions"><button data-edit="${key}" data-id="${row.id}">Editar</button><button class="danger-link" data-delete="${key}" data-id="${row.id}">Excluir</button></div></td></tr>`).join('')}</tbody></table></div>`;
}
function cellValue(key,field,value){
 if(field==='propertyId') return esc(propertyName(value));
 if(field==='cropId') return esc(cropName(value));
 if(field==='area') return number(value)+' ha';
 if(field==='status') return `<span class="status-pill ${value==='Ativa'?'is-active':'is-muted'}">${esc(value)}</span>`;
 if(field==='cycleDays') return value?number(value):'—';
 return esc(value||'—');
}
function openModal(key,id=null){state.modal=key;state.editingId=id;render();}
function modalContent(){
 const key=state.modal,cfg=CONFIG[key],old=state.editingId?state.db[key].find(x=>x.id===state.editingId):{};
 const fields=cfg.fields.map(([name,label,type,required])=>fieldHTML(name,label,type,required,old?.[name]??'')).join('');
 return `<div class="modal-backdrop" data-close><section class="modal" role="dialog" aria-modal="true" aria-labelledby="modal-title"><div class="modal-head"><div><p class="eyebrow">CADASTRO</p><h2 id="modal-title">${state.editingId?'Editar':'Nova'} ${cfg.singular.toLowerCase()}</h2></div><button class="modal-x" data-close aria-label="Fechar">×</button></div><form id="record-form" data-key="${key}"><div class="form-grid">${fields}</div><div class="form-actions"><button type="button" class="secondary-button" data-close>Cancelar</button><button class="primary-button" type="submit">Salvar registro</button></div></form></section></div>`;
}
function fieldHTML(name,label,type,required,value){
 let control='';
 if(type==='property'||type==='crop'){
  const items=state.db[type==='property'?'properties':'crops'];
  control=`<select name="${name}" ${required?'required':''}><option value="">Selecione</option>${items.map(x=>`<option value="${x.id}" ${x.id===value?'selected':''}>${esc(x.name)}</option>`).join('')}</select>`;
 } else if(type==='status'){
  control=`<select name="${name}" required><option ${value==='Planejada'?'selected':''}>Planejada</option><option ${value==='Ativa'?'selected':''}>Ativa</option><option ${value==='Concluída'?'selected':''}>Concluída</option><option ${value==='Cancelada'?'selected':''}>Cancelada</option></select>`;
 } else if(type==='textarea'){
  control=`<textarea name="${name}" rows="3">${esc(value)}</textarea>`;
 } else {
  control=`<input name="${name}" type="${type}" value="${esc(value)}" ${type==='number'?'min="0" step="0.01"':''} ${required?'required':''}>`;
 }
 const wide=type==='textarea'||name==='name'?'field-wide':'';
 return `<label class="form-field ${wide}"><span>${label}${required?' *':''}</span>${control}</label>`;
}
function submitForm(event){
 event.preventDefault();
 const form=event.currentTarget,key=form.dataset.key,cfg=CONFIG[key],data=Object.fromEntries(new FormData(form).entries());
 const validationError=validateRecord(key,data,state.db);
 if(validationError){notify(validationError);return;}
 for(const [name,label,type] of cfg.fields) if(type==='number') data[name]=data[name]===''?null:Number(data[name]);
 const now=new Date().toISOString();
 if(state.editingId){
  const index=state.db[key].findIndex(x=>x.id===state.editingId);
  if(index>=0) state.db[key][index]=updateRecord(state.db[key][index],data,now);
 }else state.db[key].push(createRecord(data,uid(),now));
 if(!saveDB()) return;
 state.modal=null;state.editingId=null;notify(cfg.singular+' salvo(a) com sucesso.');
}
function removeRecord(key,id){
 const record=state.db[key].find(x=>x.id===id);
 if(!record||!confirm('Excluir “'+record.name+'”? Esta ação não pode ser desfeita.')) return;
 const blocker=deletionBlocker(key,id,state.db);
 if(blocker){notify(blocker);return;}
 state.db[key]=state.db[key].filter(x=>x.id!==id);
 if(saveDB()) notify('Registro excluído.');
}
document.addEventListener('click',event=>{
 const button=event.target.closest('#export-data');
 if(button){
  const blob=new Blob([JSON.stringify({schemaVersion:1,exportedAt:new Date().toISOString(),...state.db},null,2)],{type:'application/json'});
  const url=URL.createObjectURL(blob),a=document.createElement('a');a.href=url;a.download='agromanager-backup.json';a.click();URL.revokeObjectURL(url);
 }
});
render();
