(function(){
  var T = window;
  if (!window.AndroidTTS) return;
  if (!T.__tts) {
    var q = [], n = 0, paused = false, synth;
    var fire = function(u, type){
      var e = {type:type, utterance:u, charIndex:0, error: type==='error'?'synthesis-failed':undefined};
      if (typeof u['on'+type]==='function') u['on'+type](e);
      (u._l[type]||[]).forEach(function(f){f.call(u,e);});
    };
    var next = function(){
      synth.speaking = q.length>0; synth.pending = q.length>1;
      if (!q.length || paused) return;
      var u = q[0]; u._id = String(++n);
      T.AndroidTTS.speak(u._id, String(u.text), u.lang||'id-ID', +u.rate||1, +u.pitch||1, u.volume==null?1:+u.volume);
    };
    var U = function(text){ this.text=text||''; this.lang='id-ID'; this.rate=1; this.pitch=1; this.volume=1; this.voice=null; this._l={}; };
    U.prototype.addEventListener = function(t,f){ (this._l[t]=this._l[t]||[]).push(f); };
    U.prototype.removeEventListener = function(t,f){ this._l[t]=(this._l[t]||[]).filter(function(x){return x!==f;}); };
    var voice = {name:'Android Indonesia', lang:'id-ID', default:true, localService:true, voiceURI:'android-id'};
    synth = {
      speaking:false, pending:false, paused:false, onvoiceschanged:null,
      speak:function(u){ q.push(u); if (q.length===1) next(); else synth.pending=true; },
      cancel:function(){ q=[]; paused=false; synth.paused=false; T.AndroidTTS.stop(); next(); },
      pause:function(){ paused=true; synth.paused=true; T.AndroidTTS.stop(); },
      resume:function(){ if(!paused) return; paused=false; synth.paused=false; next(); },
      getVoices:function(){ return [voice]; },
      addEventListener:function(t,f){ if(t==='voiceschanged') setTimeout(f,0); },
      removeEventListener:function(){}
    };
    T.__tts = {synth:synth, U:U, event:function(id,type){
      var u=q[0]; if(!u||u._id!==id||paused) return;
      if(type==='start'){ fire(u,type); return; }
      q.shift(); synth.speaking=q.length>0; fire(u,type); if(q.length && q[0]._id===undefined) next();
    }};
  }
  var install = function(w){
    try {
      if (!w.speechSynthesis) {
        Object.defineProperty(w,'speechSynthesis',{value:T.__tts.synth,configurable:true});
        w.SpeechSynthesisUtterance = T.__tts.U;
      }
      var f = w.document.querySelectorAll('iframe');
      for (var i=0;i<f.length;i++) install(f[i].contentWindow);
    } catch(e) {}
  };
  install(T);
  if (!T.__ttsTimer) T.__ttsTimer = setInterval(function(){install(T);}, 500);
})();
