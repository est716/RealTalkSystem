import{c as d,u as V,r as i,o as N,a as j,b as B,d as v,e as t,f as R,g as a,h as m,i as n,w as g,j as I,k as D,v as x,t as u,_ as P,F as S,l as E,X as U,m as F,n as z,p as T,q as c,s as H}from"./index-D_ahGw8_.js";import{_ as X,r as G,M as J}from"./_plugin-vue_export-helper-dKzBiLxE.js";/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const K={name:"chevron-right",size:24,node:[["path",{d:"m9 18 6-6-6-6",key:"mthhwq"}]]},O=d(K);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const Q={name:"clock-3",size:24,node:[["circle",{cx:"12",cy:"12",r:"10",key:"1mglay"}],["path",{d:"M12 6v6h4",key:"135r8i"}]]},W=d(Q);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const Y={name:"compass",size:24,node:[["circle",{cx:"12",cy:"12",r:"10",key:"1mglay"}],["path",{d:"m16.24 7.76-1.804 5.411a2 2 0 0 1-1.265 1.265L7.76 16.24l1.804-5.411a2 2 0 0 1 1.265-1.265z",key:"9ktpf1"}]]},Z=d(Y);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const ee={name:"plus",size:24,node:[["path",{d:"M5 12h14",key:"1ays0h"}],["path",{d:"M12 5v14",key:"s699le"}]]},te=d(ee);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const oe={name:"refresh-cw",size:24,node:[["path",{d:"M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8",key:"v9h5vc"}],["path",{d:"M21 3v5h-5",key:"1q7to0"}],["path",{d:"M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16",key:"3uifl3"}],["path",{d:"M8 16H3v5",key:"1cv678"}]]},ae=d(oe);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const se={name:"rotate-ccw-clock",size:24,node:[["path",{d:"M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8",key:"1357e3"}],["path",{d:"M3 3v5h5",key:"1xhq8a"}],["path",{d:"M12 7v5l4 2",key:"1fdv2h"}]],aliases:["history"]},ne=d(se);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const le={name:"search",size:24,node:[["path",{d:"m21 21-4.34-4.34",key:"14j7rj"}],["circle",{cx:"11",cy:"11",r:"8",key:"4ej97u"}]]},re=d(le),ie={class:"panel"},ue={class:"row"},ce={class:"field"},de={key:0,role:"alert"},ve={key:1},me={key:2},pe={class:"field"},ye={key:0,role:"alert"},fe=["disabled"],he={__name:"RoomLobbyPage",setup(ke){const h=V().name==="Recent",$=T(),w=i(null),p=i(""),l=i(""),b=i(!1);let M,k=0;async function y(){const s=++k;try{const e=await z.get("getRoomList");if(C.value=Date.now(),s!==k)return;const r=G(e);w.value=h?r:e,l.value=""}catch{s===k&&(l.value="無法更新清單，請稍後重試。")}}async function q(){b.value=!0;try{const s=await z.post("createRoom",{roomName:p.value});$.push("/chatRoom/"+s.id)}catch{l.value="建立失敗，請重試。"}finally{b.value=!1}}N(()=>{y(),M=setInterval(y,3e4),window.addEventListener("focus",y)}),j(()=>{k++,clearInterval(M),window.removeEventListener("focus",y)});const f=i(""),_=i(),C=i(Date.now()),L=B(()=>{const s=(w.value||[]).filter(e=>e.name?.toLowerCase().includes(f.value.trim().toLowerCase()));return h?s:s.sort((e,r)=>r.lastActiveAt.localeCompare(e.lastActiveAt))});function A(s){const e=Math.floor((C.value-Date.parse(s))/6e4);return e<1?"剛剛活躍":(e<60?e+" 分鐘":Math.floor(e/60)+" 小時")+"前活躍"}return(s,e)=>{const r=I("RouterLink");return c(),v("main",ie,[t("div",ue,[e[6]||(e[6]=t("h1",null,"聊天室大廳",-1)),t("button",{class:"primary",onClick:e[0]||(e[0]=o=>_.value.showModal())},[a(n(te)),e[5]||(e[5]=m("建立聊天室",-1))])]),e[14]||(e[14]=t("p",null,"連續 24 小時沒有新訊息，房間和聊天紀錄就會消失。",-1)),t("nav",null,[a(r,{to:"/startPage"},{default:g(()=>[a(n(Z)),e[7]||(e[7]=m("所有聊天室",-1))]),_:1,__:[7]}),a(r,{to:"/recent"},{default:g(()=>[a(n(ne)),e[8]||(e[8]=m("近期加入",-1))]),_:1,__:[8]}),t("button",{title:"重新整理","aria-label":"重新整理",onClick:y},[a(n(ae))])]),t("div",ce,[a(n(re)),D(t("input",{type:"search","aria-label":"搜尋聊天室","onUpdate:modelValue":e[1]||(e[1]=o=>f.value=o),placeholder:"搜尋聊天室名稱"},null,512),[[x,f.value]])]),l.value&&!_.value?.open?(c(),v("p",de,u(l.value),1)):w.value?L.value.length?R("",!0):(c(),v("section",me,[e[9]||(e[9]=t("img",{src:P,width:"132",alt:""},null,-1)),t("h3",null,u(f.value?"找不到符合的聊天室":h?"還沒有近期加入的聊天室":"邀請大家聊點什麼吧！"),1),t("p",null,u(f.value?"試試其他關鍵字":h?"離開聊天室後，你可以在這裡找到它。":"目前沒有聊天室，建立第一個話題吧。"),1)])):(c(),v("p",ve,"載入中…")),(c(!0),v(S,null,E(L.value,o=>(c(),H(r,{class:"room",key:o.id,to:"/chatRoom/"+o.id},{default:g(()=>[t("b",null,[a(n(J))]),t("div",null,[m(u(o.name),1),t("small",null,[a(n(W),{size:14}),m(" "+u(A(o.lastActiveAt))+" · #"+u(o.id.slice(0,5)),1)])]),t("span",null,[e[10]||(e[10]=m("加入 ",-1)),a(n(O))])]),_:2},1032,["to"]))),128)),t("dialog",{ref_key:"dialog",ref:_,onClose:e[4]||(e[4]=o=>{p.value="",l.value=""})},[t("button",{class:"close","aria-label":"關閉",onClick:e[2]||(e[2]=o=>_.value.close())},[a(n(U))]),e[12]||(e[12]=t("h2",null,"建立聊天室",-1)),e[13]||(e[13]=t("p",null,"房間對所有人開放，建立者無法手動刪除。",-1)),t("form",{onSubmit:F(q,["prevent"])},[e[11]||(e[11]=t("label",{for:"room"},"聊天室名稱",-1)),t("div",pe,[D(t("input",{id:"room",autofocus:"",maxlength:"40","onUpdate:modelValue":e[3]||(e[3]=o=>p.value=o),required:"",placeholder:"例如：今天的小確幸"},null,512),[[x,p.value,void 0,{trim:!0}]])]),l.value?(c(),v("p",ye,u(l.value),1)):R("",!0),t("button",{class:"primary",disabled:b.value||!p.value},"建立並加入",8,fe)],32)],544)])}}},be=X(he,[["__scopeId","data-v-3c8b8d95"]]);export{be as default};
