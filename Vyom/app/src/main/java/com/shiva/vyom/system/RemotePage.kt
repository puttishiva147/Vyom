package com.shiva.vyom.system

/** The page that opens on the phone after scanning the QR code: touchpad, keyboard and shortcuts. */
object RemotePage {
    val HTML = """
<!doctype html>
<html><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<title>Vyom Remote</title>
<style>
*{box-sizing:border-box;-webkit-tap-highlight-color:transparent}
html,body{margin:0;height:100%;background:#0B0B0C;color:#EDEDEA;font-family:ui-monospace,Menlo,Consolas,monospace;overscroll-behavior:none}
body{display:flex;flex-direction:column;background-image:radial-gradient(#1B1B1F 1.2px,transparent 1.4px);background-size:22px 22px}
header{display:flex;align-items:center;gap:10px;padding:14px 16px;border-bottom:1px solid #2A2A2F;font-size:12px;letter-spacing:.2em}
#dot{width:9px;height:9px;border-radius:50%;background:#5A5A60}
#dot.on{background:#FF4D2E}
#st{margin-left:auto;color:#808086;letter-spacing:.06em;font-size:11px;text-align:right}
nav{display:flex;border-bottom:1px solid #2A2A2F}
nav button{flex:1;background:none;border:0;color:#808086;padding:14px 0;font:inherit;font-size:12px;letter-spacing:.2em}
nav button.on{color:#EDEDEA;box-shadow:inset 0 -2px #FF4D2E}
main{flex:1;display:flex;flex-direction:column;padding:14px;min-height:0}
.tab{display:none;flex:1;flex-direction:column;gap:10px;min-height:0;overflow:auto}
.tab.on{display:flex}
#pad{flex:1;min-height:180px;border:1px solid #2A2A2F;border-radius:20px;background:#111113;display:flex;align-items:center;justify-content:center;color:#3A3A40;font-size:12px;letter-spacing:.3em;user-select:none;-webkit-user-select:none;touch-action:none}
.row{display:flex;gap:10px}
.btn{flex:1;background:#111113;border:1px solid #2A2A2F;border-radius:14px;color:#EDEDEA;padding:15px 4px;font:inherit;font-size:11px;letter-spacing:.12em;text-align:center}
.btn:active{border-color:#FF4D2E}
.btn.on{border-color:#FF4D2E;color:#FF4D2E}
textarea{width:100%;height:92px;background:#111113;border:1px solid #2A2A2F;border-radius:14px;color:#EDEDEA;font:inherit;font-size:18px;padding:14px;outline:0;resize:none}
textarea:focus{border-color:#FF4D2E}
h3{margin:10px 0 0;color:#808086;font-weight:400;font-size:11px;letter-spacing:.24em}
#msg{position:fixed;left:50%;bottom:22px;transform:translateX(-50%);background:#111113;border:1px solid #2A2A2F;border-radius:12px;padding:10px 16px;font-size:12px;letter-spacing:.08em;display:none;max-width:90vw}
</style></head><body>
<header><div id="dot"></div><div>VYOM REMOTE</div><div id="st">connecting</div></header>
<nav><button data-t="pad" class="on">PAD</button><button data-t="keys">KEYS</button><button data-t="more">MORE</button></nav>
<main>
<section class="tab on" id="pad-t">
  <div id="pad">TOUCHPAD</div>
  <div class="row"><button class="btn" id="click">CLICK</button><button class="btn" id="long">LONG PRESS</button><button class="btn" id="drag">DRAG: OFF</button></div>
  <div class="row"><button class="btn" data-g="back">BACK</button><button class="btn" data-g="home">HOME</button><button class="btn" data-g="recents">RECENTS</button></div>
</section>
<section class="tab" id="keys-t">
  <textarea id="ta" placeholder="type here, text goes to the TV" autocomplete="off" autocapitalize="off" spellcheck="false"></textarea>
  <div class="row"><button class="btn" data-k="enter">ENTER</button><button class="btn" data-k="backspace">BACKSPACE</button></div>
  <h3>ARROWS (ANDROID 13+ ON THE TV)</h3>
  <div class="row"><button class="btn" data-k="left">LEFT</button><button class="btn" data-k="up">UP</button><button class="btn" data-k="down">DOWN</button><button class="btn" data-k="right">RIGHT</button></div>
  <div class="row"><button class="btn" data-k="ok">OK / SELECT</button></div>
</section>
<section class="tab" id="more-t">
  <h3>EDIT</h3>
  <div class="row"><button class="btn" data-c="copy">COPY</button><button class="btn" data-c="paste">PASTE</button><button class="btn" data-c="cut">CUT</button><button class="btn" data-c="all">SELECT ALL</button></div>
  <h3>VYOM</h3>
  <div class="row"><button class="btn" data-a="spotlight">SPOTLIGHT</button><button class="btn" data-a="terminal">TERMINAL</button></div>
  <h3>SYSTEM</h3>
  <div class="row"><button class="btn" data-g="notifications">NOTIFICATIONS</button><button class="btn" data-g="power">POWER MENU</button></div>
  <div class="row"><button class="btn" data-g="lock">LOCK</button><button class="btn" data-g="screenshot">SCREENSHOT</button></div>
  <h3>VOLUME</h3>
  <div class="row"><button class="btn" data-v="down">VOL -</button><button class="btn" data-v="mute">MUTE</button><button class="btn" data-v="up">VOL +</button></div>
</section>
</main>
<div id="msg"></div>
<script>
var KEY=(new URLSearchParams(location.search)).get('k')||'';
var api=0;
function toast(t){var m=document.getElementById('msg');m.textContent=t;m.style.display='block';clearTimeout(toast.h);toast.h=setTimeout(function(){m.style.display='none';},1800);}
function setSt(on,t){document.getElementById('dot').className=on?'on':'';document.getElementById('st').textContent=t;}
function send(o){
  fetch('/e',{method:'POST',headers:{'X-Vyom-Key':KEY},body:JSON.stringify(o)})
   .then(function(r){return r.json();})
   .then(function(j){if(j&&j.ok===false&&j.msg)toast(j.msg);else if(j&&j.msg)toast(j.msg);})
   .catch(function(){setSt(false,'offline');});
}
function poll(){
  fetch('/s',{headers:{'X-Vyom-Key':KEY}}).then(function(r){return r.json();}).then(function(j){
    api=j.api||0;
    if(j.service)setSt(true,'TV connected'); else setSt(false,'TV input is OFF: enable Vyom Input on the TV');
  }).catch(function(){setSt(false,'offline');});
}
poll();setInterval(poll,2500);

// tabs
var tabs=document.querySelectorAll('nav button');
tabs.forEach(function(b){b.addEventListener('click',function(){
  tabs.forEach(function(x){x.className='';});b.className='on';
  document.querySelectorAll('.tab').forEach(function(t){t.className='tab';});
  document.getElementById(b.getAttribute('data-t')+'-t').className='tab on';
});});

// touchpad
var pad=document.getElementById('pad');
var ax=0,ay=0,sy=0,lx=0,ly=0,t0=0,moved=false,longTimer=null,longFired=false,two=false,dragOn=false,dragging=false;
function cx(e){return e.touches[0].clientX;} function cy(e){return e.touches[0].clientY;}
setInterval(function(){
  if(ax!==0||ay!==0){send({t:'move',dx:ax,dy:ay});ax=0;ay=0;}
  if(sy!==0){send({t:'scroll',dy:sy});sy=0;}
},30);
pad.addEventListener('touchstart',function(e){
  e.preventDefault();
  two=e.touches.length>1; moved=false; longFired=false; t0=Date.now();
  lx=two?(e.touches[0].clientX+e.touches[1].clientX)/2:cx(e);
  ly=two?(e.touches[0].clientY+e.touches[1].clientY)/2:cy(e);
  if(dragOn&&!dragging&&!two){send({t:'dragStart'});dragging=true;}
  clearTimeout(longTimer);
  if(!two&&!dragOn){longTimer=setTimeout(function(){if(!moved){longFired=true;send({t:'long'});}},550);}
},{passive:false});
pad.addEventListener('touchmove',function(e){
  e.preventDefault();
  var x,y;
  if(e.touches.length>1){x=(e.touches[0].clientX+e.touches[1].clientX)/2;y=(e.touches[0].clientY+e.touches[1].clientY)/2;two=true;}
  else{x=cx(e);y=cy(e);}
  var dx=x-lx,dy=y-ly;lx=x;ly=y;
  if(Math.abs(dx)+Math.abs(dy)>1.5)moved=true;
  if(two){sy+=dy*-3;}else{ax+=dx*1.9;ay+=dy*1.9;}
},{passive:false});
pad.addEventListener('touchend',function(e){
  e.preventDefault();
  clearTimeout(longTimer);
  if(e.touches.length>0)return;
  if(dragging){send({t:'dragEnd'});dragging=false;dragOn=false;var d=document.getElementById('drag');d.className='btn';d.textContent='DRAG: OFF';return;}
  if(!moved&&!two&&!longFired&&Date.now()-t0<300)send({t:'tap'});
  two=false;
},{passive:false});
document.getElementById('click').addEventListener('click',function(){send({t:'tap'});});
document.getElementById('long').addEventListener('click',function(){send({t:'long'});});
document.getElementById('drag').addEventListener('click',function(){
  dragOn=!dragOn;this.className=dragOn?'btn on':'btn';this.textContent=dragOn?'DRAG: ON (touch & move)':'DRAG: OFF';
});

// buttons
document.querySelectorAll('[data-g]').forEach(function(b){b.addEventListener('click',function(){send({t:'global',a:b.getAttribute('data-g')});});});
document.querySelectorAll('[data-k]').forEach(function(b){b.addEventListener('click',function(){
  var k=b.getAttribute('data-k');
  if(['up','down','left','right','ok'].indexOf(k)>=0&&api&&api<33){toast('Arrow keys need Android 13+ on the TV');return;}
  send({t:'key',k:k});
});});
document.querySelectorAll('[data-c]').forEach(function(b){b.addEventListener('click',function(){send({t:'combo',c:b.getAttribute('data-c')});});});
document.querySelectorAll('[data-a]').forEach(function(b){b.addEventListener('click',function(){send({t:'vyom',a:b.getAttribute('data-a')});});});
document.querySelectorAll('[data-v]').forEach(function(b){b.addEventListener('click',function(){send({t:'vol',d:b.getAttribute('data-v')});});});

// keyboard
var ta=document.getElementById('ta'),last='';
ta.addEventListener('input',function(){
  var v=ta.value;
  if(v.length>last.length){send({t:'text',s:v.slice(last.length)});}
  else if(v.length<last.length){for(var i=0;i<last.length-v.length;i++)send({t:'key',k:'backspace'});}
  last=v;
  if(v.length>40){ta.value='';last='';}
});
ta.addEventListener('keydown',function(e){
  if(e.key==='Enter'){e.preventDefault();send({t:'key',k:'enter'});ta.value='';last='';}
  else if(e.key==='Backspace'&&ta.value===''){send({t:'key',k:'backspace'});}
});
</script>
</body></html>
""".trimIndent()
}
