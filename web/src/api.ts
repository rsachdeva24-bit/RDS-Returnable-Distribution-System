export type Session={token:string;name:string;role:string};
export class Api {
  token='';
  async request<T>(method:string,path:string,body?:unknown):Promise<T>{const r=await fetch('/api'+path,{method,headers:{'Content-Type':'application/json',...(this.token?{Authorization:`Bearer ${this.token}`}:{})},body:body===undefined?undefined:JSON.stringify(body)});const text=await r.text();let data:unknown={};try{data=text?JSON.parse(text):{};}catch{console.error('RDS API response',text);throw new Error(text.includes('parameter name information')?'The service could not complete this request. Please try again.':(text||'Invalid server response'));}if(!r.ok){const message=(data as {error?:string}).error||'Request failed';console.error('RDS API request failed',{method,path,status:r.status,message});throw new Error(message.includes('parameter name information')?'The service could not complete this request. Please try again.':message)}return data as T;}
}
export const api=new Api();
