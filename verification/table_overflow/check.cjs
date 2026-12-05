// Approval acknowledges actual owner consent for this delivery scope.
if (process.env.PAT_TEST_APPROVED !== "1") {
  throw new Error("Actual Pat approval for this delivery scope is required; no tests run.");
}
const fs=require('fs'),vm=require('vm'),assert=require('assert/strict');
const html=fs.readFileSync(process.argv[2],'utf8');
const scripts=[...html.matchAll(/<script>([\s\S]*?)<\/script>/g)].map(m=>m[1]);
const listeners={}; let observed=[],ready;
function box(width,content){return {clientWidth:width,scrollWidth:content,attrs:{},setAttribute(k,v){this.attrs[k]=v},removeAttribute(k){delete this.attrs[k]},querySelector(){return {}},classList:{contains:x=>x==='table-scroll'}};}
const narrow=box(320,320),wide=box(320,900),tables=[narrow,wide];
const context={document:{querySelectorAll:q=>q==='.table-scroll'?tables:[],addEventListener:(k,f)=>listeners[k]=f,fonts:{ready:{then:f=>ready=f}}},window:{addEventListener:(k,f)=>listeners[k]=f,ResizeObserver:true},ResizeObserver:class{constructor(f){this.update=f;context.resize=f}observe(x){observed.push(x)}},location:{href:''}};
vm.createContext(context); scripts.forEach(s=>vm.runInContext(s,context));
assert.equal(narrow.attrs['data-overflow'],undefined);
assert.equal(wide.attrs['data-overflow'],'true');assert.equal(wide.attrs.tabindex,'0');assert.equal(observed.length,4);
wide.clientWidth=1000;context.resize();assert.equal(wide.attrs['data-overflow'],undefined);assert.equal(wide.attrs['aria-label'],undefined);
narrow.scrollWidth=600;ready();assert.equal(narrow.attrs['data-overflow'],'true');
narrow.scrollWidth=320;listeners.resize();assert.equal(narrow.attrs.tabindex,undefined);
listeners.click({target:wide,preventDefault(){throw Error('cue navigated')}});assert.equal(context.location.href,'');
const cell={closest:q=>q==='a'?null:{dataset:{sourceOffset:'28'}}};let prevented=false;
listeners.click({target:cell,preventDefault(){prevented=true}});assert.equal(context.location.href,'mdsrc:28');assert.ok(prevented);
assert.match(html,/@media print\{\.table-scroll\[data-overflow\]::before\{display:none\}\}/);
console.log('PASS actual rendered scripts: fitting/overflowing tables, resize/font changes, accessibility cleanup, cue stays in Read, cell source navigation retained. DOM geometry is simulated; native layout separately required.');
