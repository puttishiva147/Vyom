package com.shiva.vyom.ui

/** The Vyom Browser start page. Self-contained: no external fonts, scripts or images. */
object StartPage {
    const val BASE = "https://vyom.start/"

    val HTML = """
<!doctype html>
<html><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>VYOM</title>
<style>
html,body{height:100%;margin:0;background:#0B0B0C;color:#EDEDEA;font-family:ui-monospace,Menlo,Consolas,"DejaVu Sans Mono",monospace}
body{background-image:radial-gradient(#1B1B1F 1.4px,transparent 1.6px);background-size:24px 24px;display:flex;flex-direction:column;align-items:center;justify-content:center}
.mark{display:grid;grid-template-columns:repeat(7,14px);gap:8px;margin-bottom:36px}
.mark i{width:14px;height:14px;border-radius:50%;background:#1E1E22}
.mark i.on{background:#EDEDEA}.mark i.r{background:#FF4D2E}
form{width:min(640px,86vw)}
.box{display:flex;align-items:center;gap:14px;background:#111113;border:1px solid #2A2A2F;border-radius:16px;padding:0 22px;height:58px}
.box b{color:#FF4D2E;font-weight:400}
input{flex:1;background:none;border:0;outline:0;color:#EDEDEA;font:inherit;font-size:18px}
.links{display:flex;flex-wrap:wrap;gap:12px;justify-content:center;margin-top:32px;max-width:760px}
.links a{color:#808086;text-decoration:none;font-size:12px;letter-spacing:.16em;text-transform:uppercase;border:1px solid #2A2A2F;border-radius:10px;padding:10px 14px}
.links a:hover,.links a:focus{color:#EDEDEA;border-color:#FF4D2E;outline:0}
small{margin-top:28px;color:#5A5A60;font-size:11px;letter-spacing:.22em}
</style></head><body>
<div class="mark" id="m"></div>
<form id="f"><div class="box"><b>&gt;</b><input id="q" autofocus autocomplete="off" spellcheck="false" placeholder="search or type a url"></div></form>
<div class="links">
<a href="https://gemini.google.com">Gemini</a>
<a href="https://labs.google/fx/tools/flow">Google Flow</a>
<a href="https://aistudio.google.com">Google AI Studio</a>
<a href="https://grok.com">Grok</a>
<a href="https://claude.ai">Claude</a>
<a href="https://chatgpt.com">ChatGPT</a>
<a href="https://claude.ai/code">Claude Code</a>
<a href="https://chatgpt.com/codex">Codex</a>
<a href="https://vercel.com/dashboard">Vercel</a>
<a href="https://app.netlify.com">Netlify</a>
<a href="https://aistudio.google.com">AI Studio</a>
<a href="https://replit.com">Replit</a>
<a href="https://github.com">GitHub</a>
<a href="https://vscode.dev">VS Code</a>
<a href="https://firebase.google.com">Firebase</a>
<a href="https://www.notion.so">Notion</a>
<a href="https://www.canva.com">Canva</a>
<a href="https://github.com/codespaces">Codespaces</a>
</div>
<small>DESKTOP MODE</small>
<script>
var rows=["X.....X","X.....X",".X...X.",".X...X.","..X.X..","...R..."];
var m=document.getElementById('m');
rows.forEach(function(r){r.split('').forEach(function(c){var d=document.createElement('i');if(c=='X')d.className='on';if(c=='R')d.className='r';m.appendChild(d);});});
document.getElementById('f').addEventListener('submit',function(e){
  e.preventDefault();
  var v=document.getElementById('q').value.trim();
  if(!v)return;
  var u;
  if(/^[a-z][a-z0-9+.-]*:\/\//i.test(v)){u=v;}
  else if(!/\s/.test(v)&&(v.indexOf('.')>0||v.indexOf('localhost')==0)){
    u=(v.indexOf('localhost')==0||/^\d+\.\d+\.\d+\.\d+/.test(v)?'http://':'https://')+v;
  } else {u='https://www.google.com/search?q='+encodeURIComponent(v);}
  location.href=u;
});
</script>
</body></html>
""".trimIndent()
}
