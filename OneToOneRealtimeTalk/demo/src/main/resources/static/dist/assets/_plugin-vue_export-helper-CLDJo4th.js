import{c as i}from"./index-DXlcs_q1.js";/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const f={name:"messages-square",size:24,node:[["path",{d:"M16 10a2 2 0 0 1-2 2H6.828a2 2 0 0 0-1.414.586l-2.202 2.202A.71.71 0 0 1 2 14.286V4a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z",key:"1n2ejm"}],["path",{d:"M20 9a2 2 0 0 1 2 2v10.286a.71.71 0 0 1-1.212.502l-2.202-2.202A2 2 0 0 0 17.172 19H10a2 2 0 0 1-2-2v-1",key:"1qfcsi"}]]},p=i(f),r="recentRooms",n=()=>JSON.parse(sessionStorage.getItem(r)||"[]"),o=e=>sessionStorage.setItem(r,JSON.stringify(e));function g(e){o([e,...n().filter(s=>s!==e)])}function l(e){o(n().filter(s=>s!==e))}function u(e){const s=new Map(e.map(t=>[t.id,t])),a=n().filter(t=>s.has(t));return o(a),a.map(t=>s.get(t))}const _=(e,s)=>{const a=e.__vccOpts||e;for(const[t,c]of s)a[t]=c;return a};export{p as M,_,g as a,l as f,u as r};
