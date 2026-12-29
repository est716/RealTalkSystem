import{_ as z,c as x,r as h,a as v}from"./world-triJJ67T.js";import{r as d,c as m,h as i,a as e,d as b,b as o,e as n,u as a,t as f,f as $,v as C,w as D,i as g,j as R,n as V,F as N,k as _}from"./index-D4rDEukH.js";import{c as u}from"./createLucideIcon-BOl6kwIo.js";import{S}from"./shield-check-CPj4_3Ne.js";import{X as B}from"./x-OBJo6vZo.js";/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const L={name:"arrow-right",size:24,node:[["path",{d:"M5 12h14",key:"1ays0h"}],["path",{d:"m12 5 7 7-7 7",key:"xquz4c"}]]},j=u(L);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const q={name:"circle-question-mark",size:24,node:[["circle",{cx:"12",cy:"12",r:"10",key:"1mglay"}],["path",{d:"M9 9.5a3 2.5 0 0 1 6 0c0 2-2 2-3 3.5",key:"1k8m61"}],["path",{d:"M12 17h.01",key:"p32p05"}]],aliases:["help-circle","circle-help"]},A=u(q);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const E={name:"dices",size:24,node:[["rect",{width:"12",height:"12",x:"2",y:"10",rx:"2",ry:"2",key:"6agr2n"}],["path",{d:"m17.92 14 3.5-3.5a2.24 2.24 0 0 0 0-3l-5-4.92a2.24 2.24 0 0 0-3 0L10 6",key:"1o487t"}],["path",{d:"M6 18h.01",key:"uhywen"}],["path",{d:"M10 14h.01",key:"ssrbsk"}],["path",{d:"M15 6h.01",key:"cblpky"}],["path",{d:"M18 9h.01",key:"2061c0"}]]},F=u(E);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const P={name:"sparkles",size:24,node:[["path",{d:"M11.017 2.814a1 1 0 0 1 1.966 0l1.051 5.558a2 2 0 0 0 1.594 1.594l5.558 1.051a1 1 0 0 1 0 1.966l-5.558 1.051a2 2 0 0 0-1.594 1.594l-1.051 5.558a1 1 0 0 1-1.966 0l-1.051-5.558a2 2 0 0 0-1.594-1.594l-5.558-1.051a1 1 0 0 1 0-1.966l5.558-1.051a2 2 0 0 0 1.594-1.594z",key:"1s2grr"}],["path",{d:"M20 2v4",key:"1rf3ol"}],["path",{d:"M22 4h-4",key:"gwowj6"}],["circle",{cx:"4",cy:"20",r:"2",key:"6kqj1y"}]],aliases:["stars"]},T=u(P);/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const U={name:"user-round",size:24,node:[["circle",{cx:"12",cy:"8",r:"5",key:"1hypcn"}],["path",{d:"M20 21a8 8 0 0 0-16 0",key:"rfgkzh"}]],aliases:["user-2"]},I=u(U),Q="/orbit.svg",X={class:"welcome"},G={class:"tag"},H={for:"name"},J={class:"field"},K={key:0,role:"alert"},O=["disabled"],W={class:"note"},Y={__name:"RoleEntryPage",setup(w){const l=d(""),r=d(!1),t=d(!1),p=y=>y[Math.floor(Math.random()*y.length)];function c(){l.value=p(["漂浮的","愛睏的","月光下的","發光的","悠哉的","迷路的","好奇的"])+p(["水獺","小幽靈","海豹","雲朵","星星","小行星","白鯨","貓頭鷹"])}async function k(){if(!(!l.value.trim()||r.value)){r.value=!0;try{await x(l.value.trim())}catch{t.value=!0}finally{r.value=!1}}}return(y,s)=>(i(),m("main",X,[s[6]||(s[6]=e("img",{class:"world",src:z,alt:"戴著耳機的小幽靈和夥伴坐在星球上聊天"},null,-1)),e("form",{class:"entry",onSubmit:D(k,["prevent"])},[e("strong",G,[o(a(T),{size:17}),s[1]||(s[1]=n(" 匿名聊天室",-1))]),s[4]||(s[4]=e("h1",null,[n("今天，你想當誰"),e("span",null,"？")],-1)),s[5]||(s[5]=e("p",null,"取個暱稱，和陌生人聊聊生活裡的小事。",-1)),e("label",H,[s[2]||(s[2]=n("角色暱稱 ",-1)),e("small",null,f(l.value.length)+" / 20",1)]),e("div",J,[o(a(I)),$(e("input",{id:"name","onUpdate:modelValue":s[0]||(s[0]=M=>l.value=M),maxlength:"20",autocomplete:"off",placeholder:"輸入你的暱稱"},null,512),[[C,l.value]]),e("button",{type:"button",title:"隨機暱稱","aria-label":"隨機暱稱",onClick:c},[o(a(F))])]),t.value?(i(),m("p",K,"連線失敗，請稍後再試。")):b("",!0),e("button",{class:"primary",disabled:r.value||!l.value.trim()},[n(f(r.value?"正在進入…":"進入大廳")+" ",1),o(a(j),{size:20})],8,O),e("small",W,[o(a(S),{size:17}),s[3]||(s[3]=n("不需註冊，關閉分頁後角色即消失",-1))])],32)]))}},Z={class:"top"},ee={key:0,class:"status"},ne={__name:"App",setup(w){const l=d();return(r,t)=>{const p=_("RouterLink"),c=_("RouterView");return i(),m(N,null,[e("header",Z,[o(p,{class:"brand",to:"/startPage"},{default:R(()=>t[2]||(t[2]=[e("img",{src:Q,width:"43",alt:""},null,-1),n("微觀世界",-1)])),_:1,__:[2]}),a(h)?(i(),m("span",ee,[e("i",{class:V({online:a(v)})},null,2),n(f(a(v)?a(h).name:"重新連線中…"),1)])):b("",!0),e("button",{class:"help","aria-label":"使用說明",onClick:t[0]||(t[0]=k=>l.value.showModal())},[o(a(A),{size:19}),t[3]||(t[3]=n("使用說明",-1))])]),a(h)?(i(),g(c,{key:r.$route.path})):(i(),g(Y,{key:0})),e("dialog",{ref_key:"help",ref:l,"aria-label":"使用說明"},[e("button",{class:"close","aria-label":"關閉",onClick:t[1]||(t[1]=k=>l.value.close())},[o(a(B))]),t[4]||(t[4]=e("h2",null,"使用說明",-1)),t[5]||(t[5]=e("h3",null,"一個分頁，一個角色",-1)),t[6]||(t[6]=e("p",null,"暱稱可以重複，名字旁的短碼幫你辨識發言者。重新整理會嘗試恢復角色，斷線超過 60 秒可能需要重新建立。",-1)),t[7]||(t[7]=e("h3",null,"所有房間都是公開的",-1)),t[8]||(t[8]=e("p",null,"任何角色都能加入並往上捲動，每次讀取 50 則歷史訊息。離開後可從「近期加入」回來，關閉分頁會清除清單。",-1)),t[9]||(t[9]=e("h3",null,"最後一則訊息後 24 小時",-1)),t[10]||(t[10]=e("p",null,"沒有新訊息的房間會連同紀錄一起刪除。關閉分頁不會撤回訊息，請勿分享個人資料。",-1))],512)],64)}}};export{ne as default};
