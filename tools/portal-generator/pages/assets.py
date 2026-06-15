#!/usr/bin/env python3
"""
assets.py — shared CSS + JS for the portal (written once per build).

Kept as Python strings so the generator stays dependency-free.
The phone-frame / preview styles must match class names emitted by
previews/render.py.
"""

CSS = r"""
*,*::before,*::after{box-sizing:border-box;margin:0;padding:0}
html,body{background:#0B1020;color:#E6EDF8;
  font-family:-apple-system,Segoe UI,Roboto,Helvetica,Arial,sans-serif;font-size:14px;line-height:1.5}
/* IDs and code stay monospace for precision */
.v.id,.rid,.kid-id,.lay-kid-id,.res .rid{font-family:'Courier New',monospace}
a{color:#3FC0FF;text-decoration:none}a:hover{text-decoration:underline}

#hdr{display:flex;align-items:center;gap:14px;padding:0 18px;height:50px;
  background:#060A14;border-bottom:1px solid #1E2A3A;position:sticky;top:0;z-index:20}
.logo{color:#00FF88;font-weight:bold;letter-spacing:2px;white-space:nowrap}
#search{flex:1;max-width:460px;position:relative}
#search input{width:100%;background:#111827;border:1px solid #233554;border-radius:6px;
  padding:6px 10px;color:#E6EDF8;font-family:inherit;font-size:12px}
#results{position:absolute;top:34px;left:0;right:0;background:#0C1322;border:1px solid #233554;
  border-radius:6px;max-height:60vh;overflow:auto;display:none;z-index:30}
#results.show{display:block}
.res{display:block;padding:7px 10px;border-bottom:1px solid #16203200}
.res:hover{background:#142036}
.res .chip{font-size:9px;padding:1px 6px;border-radius:10px;background:#233554;color:#A8B6CE;margin-right:6px}
.res .rid{color:#00FF88;font-size:11px}
.res .rn{color:#E6EDF8;display:block;font-size:12px;margin-top:1px}

.crumb{padding:10px 18px;font-size:11px;color:#A8B6CE;border-bottom:1px solid #16202F;background:#08101C}
.crumb a{color:#A8B6CE}.crumb a:hover{color:#00BFFF}
.crumb .sep{color:#6E7E97;margin:0 5px}

.navbtns{display:flex;gap:8px;padding:10px 18px}
.navbtns a{background:#111827;border:1px solid #233554;border-radius:5px;padding:5px 12px;
  color:#E6EDF8;font-size:11px}
.navbtns a:hover{border-color:#00FF88;text-decoration:none}

/* ── page name heading (the human name is the primary label; ID is secondary) ── */
.page-head{padding:6px 18px 0}
.page-title{font-size:24px;font-weight:700;color:#E6EDF8;line-height:1.25;word-break:break-word}
.page-id{font-family:'Courier New',monospace;font-size:11px;color:#00FF88;margin-top:3px;word-break:break-all}

#main{display:grid;grid-template-columns:520px 1fr;gap:22px;padding:8px 18px 40px;align-items:start}
@media(max-width:900px){#main{grid-template-columns:1fr}}

.panel{background:#0E1526;border:1px solid #243A52;border-radius:10px;padding:18px}
.panel h2{font-size:12px;text-transform:uppercase;letter-spacing:1px;color:#9FB2CC;margin-bottom:12px}

/* ── metadata panel ── */
.kv{margin-bottom:11px}
.kv .k{font-size:11px;text-transform:uppercase;color:#9FB2CC;letter-spacing:1px}
.kv .v{font-size:14px;color:#E6EDF8;word-break:break-word}
.kv .v.id{color:#00FF88}
.cite{color:#FFD166;font-size:13px;line-height:20px}
.tagrow{display:flex;flex-wrap:wrap;gap:5px}
.tag{background:#1C2537;border:1px solid #233554;border-radius:12px;padding:2px 9px;font-size:10px;color:#A8B6CE}
.typechip{display:inline-block;background:#142036;border:1px solid #233554;border-radius:5px;
  padding:2px 9px;font-size:11px;color:#00BFFF}
.devchip{background:#3A1C1C;border-color:#FF4444;color:#FF6B6B}

.kids{margin-top:6px}
.kids a{display:flex;align-items:center;gap:8px;padding:7px 9px;border:1px solid #16202F;
  border-radius:6px;margin-bottom:5px;background:#0A1120}
.kids a:hover{border-color:#00FF88;text-decoration:none;background:#0E1626}
.kids .kt{font-size:10px;color:#7E8DA6;text-transform:uppercase;min-width:78px}
.kids .kn{color:#E6EDF8;font-size:13px}
.kids .kid-id{color:#6E7E97;font-size:10px;margin-left:auto}

/* ── preview / phone frame ── */
/* Preview is a SCROLLABLE viewport: tall full-screen captures show at full
   width (sharp) and you scroll down through them like the real device, instead
   of being squashed to fit the height (which made them tiny + blurry). */
.preview-wrap{display:flex;justify-content:center;align-items:flex-start;
  padding:14px;background:#0A1020;border:1px solid #1A2740;border-radius:10px;
  max-height:84vh;overflow:auto;scrollbar-width:thin}
.preview-wrap::-webkit-scrollbar{width:10px;height:10px}
.preview-wrap::-webkit-scrollbar-thumb{background:#26354F;border-radius:6px}
.preview-wrap::-webkit-scrollbar-track{background:#0A1020}
.phone{width:280px;height:560px;background:#05080F;border:8px solid #1A2433;border-radius:30px;
  position:relative;overflow:hidden;box-shadow:0 10px 40px #0008}
.phone-notch{position:absolute;top:0;left:50%;transform:translateX(-50%);width:120px;height:20px;
  background:#1A2433;border-radius:0 0 14px 14px;z-index:2}
.phone-screen{width:100%;height:100%;border:0;background:#0A0E1A;overflow:auto;padding:30px 16px 16px}
iframe.phone-screen{padding:0}
.pv-head{color:#00FF88;font-size:15px;font-weight:bold;margin-bottom:4px}
.pv-sub{color:#A8B6CE;font-size:11px;margin-bottom:14px}
.pv-course-icon{font-size:40px;text-align:center;margin:18px 0 8px}
.pv-list{display:flex;flex-direction:column;gap:7px}
.pv-row{display:flex;align-items:center;gap:8px;background:#101A2C;border:1px solid #1E2A3A;
  border-radius:7px;padding:9px}
.pv-dot{width:8px;height:8px;border-radius:50%;flex-shrink:0}
.pv-row-t{font-size:12px;color:#E6EDF8}
.pv-more{color:#9AABC3;font-size:11px;text-align:center;padding:6px}
.pv-cards{display:flex;flex-direction:column;gap:8px}
.pv-card{background:#101A2C;border:1px solid #1E2A3A;border-left:3px solid #00BFFF;
  border-radius:7px;padding:11px;font-size:12px;color:#E6EDF8}
.pv-content{color:#D4DDEF;font-size:12px;line-height:1.7;white-space:pre-wrap}
.pv-block-tag{display:inline-block;border:1px solid;border-radius:5px;padding:2px 10px;
  font-size:10px;text-transform:uppercase;letter-spacing:1px;margin-bottom:10px}
.pv-block-body{display:flex;flex-direction:column;gap:8px}
.pv-field{background:#0E1626;border:1px solid #1A2433;border-radius:6px;padding:8px}
.pv-field-k{display:block;color:#9AABC3;font-size:9px;text-transform:uppercase;margin-bottom:3px}
.pv-field-v{color:#D4DDEF;font-size:11px;line-height:1.6;white-space:pre-wrap}
.pv-err{color:#FF6B6B;padding:20px;font-size:11px}

/* ── PNG screenshot preview + layout sidecar rows ── */
/* small elements (icons/chips) are upscaled to a readable size; big screens fit */
/* Full width of the (now wider) preview column so the capture stays sharp; no
   max-height — tall screens overflow and the .preview-wrap scrolls instead. */
img.shot{width:100%;max-width:520px;height:auto;min-width:320px;
  border:1px solid #243A52;border-radius:10px;display:block;background:#0A0E1A;
  image-rendering:auto;box-shadow:0 10px 40px #0008}
/* zoom toggle: show the capture at its real pixel width (scroll to pan) */
img.shot.zoom{max-width:none;width:auto;cursor:zoom-out}
.hl-wrap img.shot{min-width:320px}
.lay-kids{display:flex;flex-direction:column;gap:4px;max-height:240px;overflow:auto;margin-top:4px}
.lay-kid{display:flex;justify-content:space-between;gap:10px;background:#0A1120;
  border:1px solid #16202F;border-radius:5px;padding:4px 8px}
.lay-kid-id{color:#00FF88;font-size:10px;word-break:break-all}
.lay-kid-box{color:#A8B6CE;font-size:10px;white-space:nowrap}
.srcchip{display:inline-block;font-size:10px;padding:2px 9px;border-radius:5px;border:1px solid}
.srcreal{background:#06231A;border-color:#00FF88;color:#00FF88}
.flowchip{display:inline-block;font-size:10px;padding:2px 8px;border-radius:5px;border:1px solid #FFB454;background:#2A1F0A;color:#FFB454;text-transform:none;min-width:0!important}
.flowin{border-color:#4A90D9;background:#0A1A2A;color:#7EB6FF}
.flowdead{border-color:#FF6B6B;background:#2A0E0E;color:#FF6B6B}

.srcapprox{background:#241A06;border-color:#FF9F43;color:#FF9F43}

/* sub-element highlighted inside its tagged ancestor's screenshot */
/* overflow:hidden clips the .hl-box spotlight shadow to the screenshot so its
   dimming stays INSIDE the image and never bleeds over the metadata panel */
.hl-wrap{position:relative;display:inline-block;max-width:100%;overflow:hidden;border-radius:10px}
.hl-wrap img.shot{display:block;max-width:100%}
.hl-box{position:absolute;border:2px solid #00FF88;background:rgba(0,255,136,0.18);
  box-shadow:0 0 0 9999px rgba(5,8,15,0.55);border-radius:2px;pointer-events:none}
.hl-cap{color:#A8B6CE;font-size:10px;text-align:center;margin-top:8px}

/* capture coverage bar */
.covbar{height:14px;background:#101A2C;border:1px solid #233554;border-radius:8px;overflow:hidden}
.covfill{height:100%;background:linear-gradient(90deg,#00BFFF,#00FF88)}
.covpct{color:#A8B6CE;font-size:12px;margin-top:8px}

/* ── measure / inspect mode (portal.js, pages with real layout JSON) ── */
.mbar{display:flex;align-items:center;gap:8px;margin-bottom:10px;flex-wrap:wrap}
.mbtn{background:#111827;border:1px solid #233554;border-radius:5px;padding:4px 12px;
  color:#A8B6CE;font-size:11px;cursor:pointer;font-family:inherit}
.mbtn:hover{border-color:#00FF88;color:#E6EDF8}
.mbtn.on{background:#06231A;border-color:#00FF88;color:#00FF88}
.mhint{color:#6E7E97;font-size:10px}
.mwrap{position:relative;display:inline-block;max-width:100%}
.mwrap.mlive{cursor:crosshair}
.mwrap.mlive a{cursor:crosshair}
.mbox{position:absolute;border:1.5px solid #00FF88;background:rgba(0,255,136,.14);
  border-radius:2px;pointer-events:none;z-index:5;display:none}
.mrule{position:absolute;border:1.5px dashed #FFB454;background:rgba(255,180,84,.12);
  border-radius:2px;pointer-events:none;z-index:5;display:none}
.mtip{position:absolute;background:#060A14;border:1px solid #233554;border-radius:6px;
  padding:6px 9px;font-size:10px;line-height:1.5;color:#E6EDF8;pointer-events:none;z-index:6;
  white-space:nowrap;box-shadow:0 4px 16px #000A;display:none}
.mtip .tn{display:block;font-weight:bold;color:#E6EDF8;font-size:11px}
.mtip .ti{display:block;color:#00FF88;font-family:'Courier New',monospace}
.mtip .ts{display:block;color:#A8B6CE}
.mtip .tc{display:block;color:#6E7E97}

.stats{display:grid;grid-template-columns:repeat(auto-fit,minmax(120px,1fr));gap:12px;padding:8px 0}
.stat{background:#0C1322;border:1px solid #1E2A3A;border-radius:9px;padding:16px;text-align:center}
.stat .n{font-size:26px;color:#00FF88;font-weight:bold}
.stat .l{font-size:10px;color:#A8B6CE;text-transform:uppercase;letter-spacing:1px;margin-top:4px}
.foot{padding:18px;color:#6E7E97;font-size:10px;text-align:center;border-top:1px solid #16202F}
"""

JS = r"""
// Index is inlined via search_index.js (works on file:// where fetch is
// blocked). The fetch path is a fallback for http:// without the js file.
let IDX = (window.SEARCH_DATA && window.SEARCH_DATA.records) || [];
if(!IDX.length){fetch(SEARCH_URL).then(r=>r.json()).then(d=>{IDX=d.records||d;}).catch(()=>{});}
const inp=document.getElementById('q'), box=document.getElementById('results');
function run(q){
  q=q.trim().toLowerCase();
  if(!q){box.classList.remove('show');box.innerHTML='';return;}
  const hits=IDX.filter(r=>r.s.includes(q)).slice(0,30);
  box.innerHTML=hits.map(r=>
    `<a class="res" href="${PAGES}${r.slug}.html">`+
    `<span class="chip">${r.type}</span><span class="rid">${r.id}</span>`+
    `<span class="rn">${r.name}</span></a>`).join('') || '<div class="res">no matches</div>';
  box.classList.add('show');
}
if(inp){inp.addEventListener('input',e=>run(e.target.value));
  document.addEventListener('click',e=>{if(!e.target.closest('#search'))box.classList.remove('show');});}

// ── Measure / inspect mode ───────────────────────────────────────────────────
// Pages with a real Compose capture inline window.MEASURE = {rootW, rootH,
// self, nodes:[{id,slug,name,x,y,w,h}]} (root pixels, xxhdpi = 3x → dp = px/3).
// Inspect: hover highlights the node under the cursor (name + ID + size),
// click opens its page. Ruler: drag a box → width × height in px + dp.
(function(){
  const M=window.MEASURE; if(!M||!M.nodes||!M.nodes.length)return;
  const img=document.querySelector('.preview-wrap img.shot'); if(!img)return;

  // overlays must share the image's box: reuse .hl-wrap or wrap the <a><img>
  let wrap=img.closest('.hl-wrap');
  if(!wrap){
    wrap=document.createElement('span'); wrap.className='mwrap';
    const a=img.closest('a')||img;
    a.parentNode.insertBefore(wrap,a); wrap.appendChild(a);
  } else wrap.classList.add('mwrap');
  const mk=c=>{const d=document.createElement('div');d.className=c;wrap.appendChild(d);return d;};
  const hl=mk('mbox'), rl=mk('mrule'), tip=mk('mtip');

  const pwrap=img.closest('.preview-wrap');
  const bar=document.createElement('div'); bar.className='mbar';
  bar.innerHTML='<button class="mbtn" data-m="inspect">⊙ Inspect</button>'+
    '<button class="mbtn" data-m="ruler">▭ Ruler</button><span class="mhint"></span>';
  pwrap.parentNode.insertBefore(bar,pwrap);
  const hint=bar.querySelector('.mhint');
  const HINTS={inspect:'hover = identify · click = open its page · Esc = exit',
               ruler:'drag a box on the screenshot to measure it · Esc = exit'};

  let mode=null, drag=null, cur=null;
  const esc=s=>String(s).replace(/&/g,'&amp;').replace(/</g,'&lt;');
  const dp=px=>Math.round(px/3*10)/10;
  const sz=(w,h)=>`${Math.round(w)} × ${Math.round(h)} px · ${dp(w)} × ${dp(h)} dp`;
  function setMode(m){
    mode=(mode===m)?null:m; drag=null; cur=null;
    bar.querySelectorAll('.mbtn').forEach(b=>b.classList.toggle('on',b.dataset.m===mode));
    hint.textContent=mode?HINTS[mode]:'';
    wrap.classList.toggle('mlive',!!mode);
    hl.style.display=rl.style.display=tip.style.display='none';
  }
  bar.querySelectorAll('.mbtn').forEach(b=>b.addEventListener('click',()=>setMode(b.dataset.m)));
  document.addEventListener('keydown',e=>{if(e.key==='Escape'&&mode)setMode(mode);});

  // cursor → root px; node px → CSS px relative to wrap
  const toPx=e=>{const r=img.getBoundingClientRect();
    return {x:(e.clientX-r.left)*M.rootW/r.width, y:(e.clientY-r.top)*M.rootH/r.height};};
  function place(el,x,y,w,h){
    const r=img.getBoundingClientRect(), wr=wrap.getBoundingClientRect();
    const sx=r.width/M.rootW, sy=r.height/M.rootH;
    el.style.left=(r.left-wr.left+x*sx)+'px'; el.style.top=(r.top-wr.top+y*sy)+'px';
    el.style.width=Math.max(1,w*sx)+'px'; el.style.height=Math.max(1,h*sy)+'px';
    el.style.display='block';
  }
  function showTip(e,html){
    tip.innerHTML=html; tip.style.display='block';
    const wr=wrap.getBoundingClientRect();
    let x=e.clientX-wr.left+14, y=e.clientY-wr.top+14;
    if(x+tip.offsetWidth>wr.width) x=Math.max(0,e.clientX-wr.left-tip.offsetWidth-10);
    if(y+tip.offsetHeight>wr.height) y=Math.max(0,e.clientY-wr.top-tip.offsetHeight-10);
    tip.style.left=x+'px'; tip.style.top=y+'px';
  }
  function hit(p){ // smallest node containing the point
    let best=null,ba=Infinity;
    for(const n of M.nodes)
      if(p.x>=n.x&&p.x<=n.x+n.w&&p.y>=n.y&&p.y<=n.y+n.h&&n.w*n.h<ba){ba=n.w*n.h;best=n;}
    return best;
  }

  wrap.addEventListener('mousemove',e=>{
    if(!mode)return;
    if(mode==='inspect'){
      const n=hit(toPx(e));
      cur=n;
      if(!n){hl.style.display=tip.style.display='none';return;}
      place(hl,n.x,n.y,n.w,n.h);
      showTip(e,`<span class="tn">${esc(n.name)}</span><span class="ti">${esc(n.id)}</span>`+
        `<span class="ts">${sz(n.w,n.h)}</span><span class="tc">click → open page</span>`);
    } else if(drag){
      const p=toPx(e);
      const x=Math.min(drag.x,p.x), y=Math.min(drag.y,p.y),
            w=Math.abs(p.x-drag.x), h=Math.abs(p.y-drag.y);
      place(rl,x,y,w,h);
      showTip(e,`<span class="ts">${sz(w,h)}</span>`);
    }
  });
  wrap.addEventListener('mousedown',e=>{
    if(mode!=='ruler')return;
    e.preventDefault(); drag=toPx(e);
    rl.style.display=tip.style.display='none';
  });
  wrap.addEventListener('mouseup',e=>{
    if(mode==='ruler'&&drag){e.preventDefault();drag=null;} // box + label stay
  });
  wrap.addEventListener('click',e=>{
    if(!mode)return;
    e.preventDefault(); e.stopPropagation();
    if(mode==='inspect'&&cur) location.href=cur.slug+'.html';
  },true);
  wrap.addEventListener('mouseleave',()=>{
    if(mode==='inspect'){hl.style.display=tip.style.display='none';cur=null;}
  });
})();

// ── Zoom / actual-size toggle for EVERY preview screenshot ───────────────────
// The preview already scrolls vertically at fit-width; this toggles the image to
// its real pixel width so you can pan/zoom for full clarity (esp. dense lessons).
(function(){
  document.querySelectorAll('.preview-wrap').forEach(function(wrap){
    var img = wrap.querySelector('img.shot'); if(!img) return;
    var prev = wrap.previousElementSibling;
    var bar = (prev && prev.classList.contains('mbar')) ? prev
            : (function(){var b=document.createElement('div');b.className='mbar';
                          wrap.parentNode.insertBefore(b,wrap);return b;})();
    var btn = document.createElement('button'); btn.className='mbtn';
    btn.textContent='⤢ Actual size';
    btn.addEventListener('click',function(){
      var z = img.classList.toggle('zoom');
      btn.classList.toggle('on', z);
      btn.textContent = z ? '⤡ Fit width' : '⤢ Actual size';
    });
    bar.appendChild(btn);
  });
})();
"""
