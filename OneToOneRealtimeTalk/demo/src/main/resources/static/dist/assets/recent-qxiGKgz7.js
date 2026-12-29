import{c}from"./createLucideIcon-BOl6kwIo.js";/**
 * @license @lucide/vue v1.96.0 - ISC
 *
 * This source code is licensed under the ISC license.
 * See the LICENSE file in the root directory of this source tree.
 */const i={name:"messages-square",size:24,node:[["path",{d:"M16 10a2 2 0 0 1-2 2H6.828a2 2 0 0 0-1.414.586l-2.202 2.202A.71.71 0 0 1 2 14.286V4a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z",key:"1n2ejm"}],["path",{d:"M20 9a2 2 0 0 1 2 2v10.286a.71.71 0 0 1-1.212.502l-2.202-2.202A2 2 0 0 0 17.172 19H10a2 2 0 0 1-2-2v-1",key:"1qfcsi"}]]},f=c(i),r="recentRooms",t=()=>JSON.parse(sessionStorage.getItem(r)||"[]"),n=e=>sessionStorage.setItem(r,JSON.stringify(e));function g(e){n([e,...t().filter(a=>a!==e)])}function p(e){n(t().filter(a=>a!==e))}function l(e){const a=new Map(e.map(s=>[s.id,s])),o=t().filter(s=>a.has(s));return n(o),o.map(s=>a.get(s))}export{f as M,g as a,p as f,l as r};
