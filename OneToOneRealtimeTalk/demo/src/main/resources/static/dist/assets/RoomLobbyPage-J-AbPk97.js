import{c,u as V,r as d,o as A,a as N,b as j,d as v,e as t,f as L,g as s,h as m,i as l,w as g,j as B,k as R,v as x,t as i,_ as I,F as P,l as S,X as E,m as U,n as z,p as F,q as u,s as T}from"./index-C_Mp2btC.js";import{_ as H,r as X,M as G}from"./_plugin-vue_export-helper-BYikhvvn.js";/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const J={name:"chevron-right",size:24,node:[["path",{d:"m9 18 6-6-6-6",key:"mthhwq"}]]},K=c(J);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const O={name:"clock-3",size:24,node:[["circle",{cx:"12",cy:"12",r:"10",key:"1mglay"}],["path",{d:"M12 6v6h4",key:"135r8i"}]]},Q=c(O);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const W={name:"compass",size:24,node:[["circle",{cx:"12",cy:"12",r:"10",key:"1mglay"}],["path",{d:"m16.24 7.76-1.804 5.411a2 2 0 0 1-1.265 1.265L7.76 16.24l1.804-5.411a2 2 0 0 1 1.265-1.265z",key:"9ktpf1"}]]},Y=c(W);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const Z={name:"plus",size:24,node:[["path",{d:"M5 12h14",key:"1ays0h"}],["path",{d:"M12 5v14",key:"s699le"}]]},ee=c(Z);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const te={name:"refresh-cw",size:24,node:[["path",{d:"M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8",key:"v9h5vc"}],["path",{d:"M21 3v5h-5",key:"1q7to0"}],["path",{d:"M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16",key:"3uifl3"}],["path",{d:"M8 16H3v5",key:"1cv678"}]]},oe=c(te);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const ae={name:"rotate-ccw-clock",size:24,node:[["path",{d:"M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8",key:"1357e3"}],["path",{d:"M3 3v5h5",key:"1xhq8a"}],["path",{d:"M12 7v5l4 2",key:"1fdv2h"}]],aliases:["history"]},se=c(ae);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const le={name:"search",size:24,node:[["path",{d:"m21 21-4.34-4.34",key:"14j7rj"}],["circle",{cx:"11",cy:"11",r:"8",key:"4ej97u"}]]},ne=c(le),re={class:"panel"},ie={class:"row"},ue={class:"field"},ce={key:0,role:"alert"},de={key:1},ve={key:2},me={class:"field"},pe={key:0,role:"alert"},ye=["disabled"],fe={__name:"RoomLobbyPage",setup(ke){const k=V().name==="Recent",D=F(),w=d(null),p=d(""),n=d(""),b=d(!1);let M,h=0;async function y(){const o=++h;try{const e=await z.get("getRoomList");if(o!==h)return;const r=X(e);w.value=k?r:e,n.value=""}catch{o===h&&(n.value="無法更新清單，請稍後重試。")}}async function $(){b.value=!0;try{const o=await z.post("createRoom",{roomName:p.value});D.push("/chatRoom/"+o.id)}catch{n.value="建立失敗，請重試。"}finally{b.value=!1}}A(()=>{y(),M=setInterval(y,3e4),window.addEventListener("focus",y)}),N(()=>{h++,clearInterval(M),window.removeEventListener("focus",y)});const f=d(""),_=d(),C=j(()=>{const o=(w.value||[]).filter(e=>e.name?.toLowerCase().includes(f.value.trim().toLowerCase()));return k?o:o.sort((e,r)=>r.lastActiveAt.localeCompare(e.lastActiveAt))});function q(o){return o<1?"剛剛活躍":(o<60?o+" 分鐘":Math.floor(o/60)+" 小時")+"前活躍"}return(o,e)=>{const r=B("RouterLink");return u(),v("main",re,[t("div",ie,[e[6]||(e[6]=t("h1",null,"聊天室大廳",-1)),t("button",{class:"primary",onClick:e[0]||(e[0]=a=>_.value.showModal())},[s(l(ee)),e[5]||(e[5]=m("建立聊天室",-1))])]),e[14]||(e[14]=t("p",null,"連續 24 小時沒有新訊息，房間和聊天紀錄就會消失。",-1)),t("nav",null,[s(r,{to:"/startPage"},{default:g(()=>[s(l(Y)),e[7]||(e[7]=m("所有聊天室",-1))]),_:1,__:[7]}),s(r,{to:"/recent"},{default:g(()=>[s(l(se)),e[8]||(e[8]=m("近期加入",-1))]),_:1,__:[8]}),t("button",{title:"重新整理","aria-label":"重新整理",onClick:y},[s(l(oe))])]),t("div",ue,[s(l(ne)),R(t("input",{type:"search","aria-label":"搜尋聊天室","onUpdate:modelValue":e[1]||(e[1]=a=>f.value=a),placeholder:"搜尋聊天室名稱"},null,512),[[x,f.value]])]),n.value&&!_.value?.open?(u(),v("p",ce,i(n.value),1)):w.value?C.value.length?L("",!0):(u(),v("section",ve,[e[9]||(e[9]=t("img",{src:I,width:"132",alt:""},null,-1)),t("h3",null,i(f.value?"找不到符合的聊天室":k?"還沒有近期加入的聊天室":"邀請大家聊點什麼吧！"),1),t("p",null,i(f.value?"試試其他關鍵字":k?"離開聊天室後，你可以在這裡找到它。":"目前沒有聊天室，建立第一個話題吧。"),1)])):(u(),v("p",de,"載入中…")),(u(!0),v(P,null,S(C.value,a=>(u(),T(r,{class:"room",key:a.id,to:"/chatRoom/"+a.id},{default:g(()=>[t("b",null,[s(l(G))]),t("div",null,[m(i(a.name),1),t("small",null,[s(l(Q),{size:14}),m(" "+i(q(a.idleMinutes))+" · #"+i(a.id.slice(0,5)),1)])]),t("span",null,[e[10]||(e[10]=m("加入 ",-1)),s(l(K))])]),_:2},1032,["to"]))),128)),t("dialog",{ref_key:"dialog",ref:_,onClose:e[4]||(e[4]=a=>{p.value="",n.value=""})},[t("button",{class:"close","aria-label":"關閉",onClick:e[2]||(e[2]=a=>_.value.close())},[s(l(E))]),e[12]||(e[12]=t("h2",null,"建立聊天室",-1)),e[13]||(e[13]=t("p",null,"房間對所有人開放，建立者無法手動刪除。",-1)),t("form",{onSubmit:U($,["prevent"])},[e[11]||(e[11]=t("label",{for:"room"},"聊天室名稱",-1)),t("div",me,[R(t("input",{id:"room",autofocus:"",maxlength:"40","onUpdate:modelValue":e[3]||(e[3]=a=>p.value=a),required:"",placeholder:"例如：今天的小確幸"},null,512),[[x,p.value,void 0,{trim:!0}]])]),n.value?(u(),v("p",pe,i(n.value),1)):L("",!0),t("button",{class:"primary",disabled:b.value||!p.value},"建立並加入",8,ye)],32)],544)])}}},we=H(fe,[["__scopeId","data-v-2583fae7"]]);export{we as default};
