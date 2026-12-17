package com.shiva.vyom.system

/** The page that opens on the phone after scanning the QR code: touchpad, keyboard and shortcuts. */
object RemotePage {
    val HTML = """
<!doctype html>
<html lang="en"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<meta name="theme-color" content="#0b0b0e">
<title>VYOM Remote</title>
<style>
:root{color-scheme:dark;--bg:#0b0b0e;--panel:#141419;--panel2:#1b1b22;--line:#303039;--fg:#f2f0ec;--muted:#92919b;--hot:#ff6248}
*{box-sizing:border-box;-webkit-tap-highlight-color:transparent}
html,body{margin:0;width:100%;height:100%;overflow:hidden;background:var(--bg);color:var(--fg);font-family:Inter,system-ui,Arial,sans-serif}
body{display:flex;flex-direction:column;max-width:760px;margin:auto;background:radial-gradient(circle at 50% 0,#202027 0,transparent 42%),var(--bg)}
header{height:62px;flex:none;display:flex;align-items:center;padding:0 18px;border-bottom:1px solid var(--line);gap:11px}
.logo{width:38px;height:38px;flex:none;display:block}.brand{font-size:15px;font-weight:800;letter-spacing:.18em}.brand small{display:block;font-size:9px;color:var(--muted);letter-spacing:.22em;font-weight:500;margin-top:3px}
#dot{width:9px;height:9px;border-radius:50%;background:#777}#dot.on{background:#49d18d;box-shadow:0 0 12px #49d18d66}
#st{margin-left:auto;font-size:11px;color:var(--muted);max-width:48%;text-align:right}
nav{display:grid;grid-template-columns:repeat(3,1fr);gap:7px;padding:10px 12px;border-bottom:1px solid var(--line)}
nav button,.btn{border:1px solid var(--line);background:var(--panel);color:var(--muted);border-radius:12px;font:600 12px system-ui;letter-spacing:.08em;padding:13px 8px;touch-action:manipulation}
nav button.on{background:#30201e;border-color:var(--hot);color:#fff}
main{flex:1;min-height:0;padding:14px;display:flex}
.tab{display:none;flex:1;min-height:0;flex-direction:column;gap:12px}.tab.on{display:flex}
.card{background:var(--panel);border:1px solid var(--line);border-radius:18px;padding:14px}
.kicker{font-size:10px;color:var(--muted);letter-spacing:.2em;font-weight:700;margin:0 0 10px}
#surface{flex:1;min-height:160px;border:1px solid #3b3b46;border-radius:22px;background:linear-gradient(145deg,#1b1b23,#111116);display:flex;align-items:center;justify-content:center;position:relative;touch-action:none;user-select:none;color:#85838f;font-size:12px;letter-spacing:.18em}
#surface:after{content:"";position:absolute;inset:12px;border:1px dashed #383842;border-radius:15px;pointer-events:none}
#surface.active{border-color:var(--hot);background:#201816}
.hint{font-size:11px;color:var(--muted);text-align:center;line-height:1.5}
.grid2{display:grid;grid-template-columns:1fr 1fr;gap:9px}.grid3{display:grid;grid-template-columns:repeat(3,1fr);gap:9px}
.btn{color:var(--fg);background:var(--panel2);min-height:48px}
.btn:active,.btn.pressed{border-color:var(--hot);background:#33201d}
.btn.primary{border-color:#874537;color:#fff;background:#321f1c}
.dpad{display:grid;grid-template-columns:repeat(3,1fr);grid-template-rows:repeat(3,minmax(54px,1fr));gap:8px;max-width:300px;width:100%;margin:auto}
.dpad .btn{font-size:19px;padding:0}.dpad .ok{border-radius:50%;background:#33201d;border-color:var(--hot);font-size:13px;font-weight:800}
textarea{width:100%;min-height:120px;flex:1;resize:none;background:var(--panel);border:1px solid var(--line);border-radius:16px;padding:16px;color:var(--fg);font:16px system-ui;outline:none}
textarea:focus{border-color:var(--hot)}
.row{display:flex;gap:9px}.row>*{flex:1}
#msg{position:fixed;bottom:18px;left:50%;transform:translateX(-50%);padding:11px 16px;background:#29242a;border:1px solid var(--line);border-radius:12px;font-size:12px;display:none;z-index:5;max-width:90vw}
@media(max-height:620px){header{height:52px}nav{padding:7px 10px}main{padding:9px}.tab{gap:8px}#surface{min-height:110px}.btn{min-height:42px}}
</style></head><body>
<header>
 <svg class="logo" viewBox="0 0 108 108" role="img" aria-label="VYOM official logo">
  <circle cx="30" cy="34" r="2.7" fill="#EDEDEA"/>
  <circle cx="38" cy="34" r="2.7" fill="#2A2A30"/>
  <circle cx="46" cy="34" r="2.7" fill="#2A2A30"/>
  <circle cx="54" cy="34" r="2.7" fill="#2A2A30"/>
  <circle cx="62" cy="34" r="2.7" fill="#2A2A30"/>
  <circle cx="70" cy="34" r="2.7" fill="#2A2A30"/>
  <circle cx="78" cy="34" r="2.7" fill="#EDEDEA"/>
  <circle cx="30" cy="42" r="2.7" fill="#EDEDEA"/>
  <circle cx="38" cy="42" r="2.7" fill="#2A2A30"/>
  <circle cx="46" cy="42" r="2.7" fill="#2A2A30"/>
  <circle cx="54" cy="42" r="2.7" fill="#2A2A30"/>
  <circle cx="62" cy="42" r="2.7" fill="#2A2A30"/>
  <circle cx="70" cy="42" r="2.7" fill="#2A2A30"/>
  <circle cx="78" cy="42" r="2.7" fill="#EDEDEA"/>
  <circle cx="30" cy="50" r="2.7" fill="#2A2A30"/>
  <circle cx="38" cy="50" r="2.7" fill="#EDEDEA"/>
  <circle cx="46" cy="50" r="2.7" fill="#2A2A30"/>
  <circle cx="54" cy="50" r="2.7" fill="#2A2A30"/>
  <circle cx="62" cy="50" r="2.7" fill="#2A2A30"/>
  <circle cx="70" cy="50" r="2.7" fill="#EDEDEA"/>
  <circle cx="78" cy="50" r="2.7" fill="#2A2A30"/>
  <circle cx="30" cy="58" r="2.7" fill="#2A2A30"/>
  <circle cx="38" cy="58" r="2.7" fill="#EDEDEA"/>
  <circle cx="46" cy="58" r="2.7" fill="#2A2A30"/>
  <circle cx="54" cy="58" r="2.7" fill="#2A2A30"/>
  <circle cx="62" cy="58" r="2.7" fill="#2A2A30"/>
  <circle cx="70" cy="58" r="2.7" fill="#EDEDEA"/>
  <circle cx="78" cy="58" r="2.7" fill="#2A2A30"/>
  <circle cx="30" cy="66" r="2.7" fill="#2A2A30"/>
  <circle cx="38" cy="66" r="2.7" fill="#2A2A30"/>
  <circle cx="46" cy="66" r="2.7" fill="#EDEDEA"/>
  <circle cx="54" cy="66" r="2.7" fill="#2A2A30"/>
  <circle cx="62" cy="66" r="2.7" fill="#EDEDEA"/>
  <circle cx="70" cy="66" r="2.7" fill="#2A2A30"/>
  <circle cx="78" cy="66" r="2.7" fill="#2A2A30"/>
  <circle cx="30" cy="74" r="2.7" fill="#2A2A30"/>
  <circle cx="38" cy="74" r="2.7" fill="#2A2A30"/>
  <circle cx="46" cy="74" r="2.7" fill="#2A2A30"/>
  <circle cx="54" cy="74" r="2.7" fill="#FF4D2E"/>
  <circle cx="62" cy="74" r="2.7" fill="#2A2A30"/>
  <circle cx="70" cy="74" r="2.7" fill="#2A2A30"/>
  <circle cx="78" cy="74" r="2.7" fill="#2A2A30"/>
 </svg>
 <div class="brand">VYOM<small>UNIVERSAL REMOTE</small></div><div id="dot"></div><div id="st">Connecting…</div>
</header>
<div id="savebar" style="display:flex;align-items:center;gap:10px;padding:8px 14px;background:#17171d;border-bottom:1px solid var(--line)">
 <span style="font-size:11px;color:var(--muted);flex:1">Create a phone shortcut</span>
 <button id="saveHome" class="btn" style="min-height:34px;padding:7px 11px;font-size:10px">CREATE SHORTCUT</button>
</div>
<nav><button class="on" data-tab="mouse">MOUSE</button><button data-tab="remote">REMOTE</button><button data-tab="keyboard">KEYBOARD</button></nav>
<main>
<section class="tab on" id="mouse">
 <div id="surface">TOUCH & MOVE</div>
 <div class="hint">Move your finger to move the TV pointer · Tap once to click · Hold to right-click</div>
 <div class="grid2"><button class="btn primary" id="leftClick">LEFT CLICK</button><button class="btn" id="rightClick">RIGHT CLICK</button></div>
 <div class="grid2"><button class="btn" id="scrollUp">SCROLL UP</button><button class="btn" id="scrollDown">SCROLL DOWN</button></div>
</section>
<section class="tab" id="remote">
 <div class="card"><p class="kicker">NAVIGATION</p><div class="dpad">
  <span></span><button class="btn" data-key="up">▲</button><span></span>
  <button class="btn" data-key="left">◀</button><button class="btn ok" data-key="ok">OK</button><button class="btn" data-key="right">▶</button>
  <span></span><button class="btn" data-key="down">▼</button><span></span>
 </div></div>
 <div class="grid3"><button class="btn" data-global="back">BACK</button><button class="btn" data-global="home">HOME</button><button class="btn" data-global="recents">RECENTS</button></div>
 <div class="grid3"><button class="btn" data-vol="down">VOL −</button><button class="btn" data-vol="mute">MUTE</button><button class="btn" data-vol="up">VOL +</button></div>
 <div class="grid2"><button class="btn" data-global="notifications">NOTIFICATIONS</button><button class="btn" data-global="power">POWER</button></div>
</section>
<section class="tab" id="keyboard">
 <div class="hint">Tap the text field, type normally on your phone, then send it to the focused TV app.</div>
 <textarea id="textInput" placeholder="Type here…" autocomplete="off" autocapitalize="off" spellcheck="false"></textarea>
 <div class="grid2"><button class="btn primary" id="sendText">SEND TEXT</button><button class="btn" data-key="enter">ENTER</button></div>
 <div class="grid3"><button class="btn" data-key="backspace">⌫</button><button class="btn" data-combo="all">SELECT ALL</button><button class="btn" data-combo="paste">PASTE</button></div>
</section>
</main><div id="msg"></div>
<script>
(function(){
const key=(new URLSearchParams(location.search)).get('k')||'';
const $=id=>document.getElementById(id);
let online=false, api=0;
function toast(t){const m=$('msg');m.textContent=t;m.style.display='block';clearTimeout(toast.timer);toast.timer=setTimeout(()=>m.style.display='none',2200)}
function status(on,t){online=on;$('dot').className=on?'on':'';$('st').textContent=t}
async function send(o){try{const r=await fetch('/e',{method:'POST',headers:{'X-Vyom-Key':key,'Content-Type':'application/json'},body:JSON.stringify(o)});if(!r.ok)throw Error('HTTP '+r.status);const j=await r.json();if(j.ok===false)toast(j.msg||'Command failed');return j}catch(e){status(false,'Connection lost');toast('Could not reach the TV. Check same Wi-Fi.');return null}}
async function poll(){try{const r=await fetch('/s',{headers:{'X-Vyom-Key':key},cache:'no-store'});if(!r.ok)throw Error();const j=await r.json();api=j.api||0;status(!!j.service,j.service?'TV input ready':'Enable VYOM Input on TV')}catch(e){status(false,'TV not reachable')}}
poll();setInterval(poll,2500);
$('saveHome').addEventListener('click',()=>{
  toast('Chrome menu ⋮ → Add to Home screen → Create shortcut. Choose Create shortcut (not Install).');
});
document.querySelectorAll('[data-tab]').forEach(b=>b.addEventListener('click',()=>{document.querySelectorAll('[data-tab]').forEach(x=>x.classList.toggle('on',x===b));document.querySelectorAll('.tab').forEach(x=>x.classList.toggle('on',x.id===b.dataset.tab))}));
document.querySelectorAll('[data-key]').forEach(b=>b.addEventListener('click',()=>send({t:'key',k:b.dataset.key})));
document.querySelectorAll('[data-global]').forEach(b=>b.addEventListener('click',()=>send({t:'global',a:b.dataset.global})));
document.querySelectorAll('[data-vol]').forEach(b=>b.addEventListener('click',()=>send({t:'vol',d:b.dataset.vol})));
document.querySelectorAll('[data-combo]').forEach(b=>b.addEventListener('click',()=>send({t:'combo',c:b.dataset.combo})));
$('leftClick').onclick=()=>send({t:'tap'});
$('rightClick').onclick=()=>send({t:'rightClick'});
$('scrollUp').onclick=()=>send({t:'scroll',dy:150});
$('scrollDown').onclick=()=>send({t:'scroll',dy:-150});
const pad=$('surface');let pointer=null,lastX=0,lastY=0,startX=0,startY=0,maxTravel=0,hold=null,longDone=false,moveX=0,moveY=0;
const CLICK_DEADZONE=14, MOVE_DEADZONE=5;
setInterval(()=>{if(moveX||moveY){const dx=moveX,dy=moveY;moveX=0;moveY=0;send({t:'move',dx:dx*2.6,dy:dy*2.6})}},35);
pad.addEventListener('contextmenu',e=>e.preventDefault());
pad.addEventListener('pointerdown',e=>{e.preventDefault();pad.setPointerCapture(e.pointerId);pointer=e.pointerId;lastX=startX=e.clientX;lastY=startY=e.clientY;maxTravel=0;moveX=0;moveY=0;longDone=false;pad.classList.add('active');hold=setTimeout(()=>{if(maxTravel<=CLICK_DEADZONE){longDone=true;send({t:'rightClick'})}},620)});
pad.addEventListener('pointermove',e=>{if(pointer!==e.pointerId)return;e.preventDefault();const dx=e.clientX-lastX,dy=e.clientY-lastY;lastX=e.clientX;lastY=e.clientY;maxTravel=Math.max(maxTravel,Math.hypot(e.clientX-startX,e.clientY-startY));if(maxTravel>MOVE_DEADZONE){clearTimeout(hold);moveX+=dx;moveY+=dy}});
function end(e){if(pointer!==e.pointerId)return;clearTimeout(hold);if(moveX||moveY){send({t:'move',dx:moveX*2.6,dy:moveY*2.6});moveX=0;moveY=0}if(maxTravel<=CLICK_DEADZONE&&!longDone)send({t:'tap'});pointer=null;pad.classList.remove('active')}
pad.addEventListener('pointerup',end);pad.addEventListener('pointercancel',e=>{clearTimeout(hold);moveX=0;moveY=0;pointer=null;pad.classList.remove('active')});
$('sendText').onclick=async()=>{const t=$('textInput').value;if(!t)return;const res=await send({t:'text',s:t});if(res&&res.ok)$('textInput').value=''};
$('textInput').addEventListener('keydown',e=>{if(e.key==='Enter'&&!e.shiftKey){e.preventDefault();send({t:'key',k:'enter'})}});
})();
</script></body></html>
""".trimIndent()
}
