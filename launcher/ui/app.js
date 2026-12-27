const { invoke } = window.__TAURI__.core;
const { listen } = window.__TAURI__.event;
const { getCurrentWindow } = window.__TAURI__.window;
const at = id => document.getElementById(id);
let choice = { memory: 4, shaders: true, textures: true, lite: false };
let busy = false;

const say = (text, bad = false) => {
  at('note').textContent = text;
  at('note').classList.toggle('bad', bad);
};

const show = () => {
  at('memory').value = choice.memory;
  at('amount').textContent = `${choice.memory} GB`;
  at('lite').checked = choice.lite;
  at('shaders').checked = choice.shaders;
  at('textures').checked = choice.textures;
};

const label = info => {
  at('play').textContent = !info.installed ? 'INSTALL' : info.latest && info.latest !== info.installed ? 'UPDATE' : 'PLAY';
  at('version').textContent = info.latest || info.installed ? `Version ${info.latest || info.installed}` : '';
};

const refresh = async () => {
  const info = await invoke('overview');
  choice = info.choice;
  show();
  label(info);
  if (info.problem) say(info.problem, true);
  else if (!info.installed) say('You need a Minecraft: Java Edition account and the official launcher.');
};

const count = async () => {
  const now = await invoke('players');
  at('light').className = now ? 'on' : 'off';
  at('online').textContent = now ? `Online, ${now[0]} of ${now[1]} players` : 'Server offline';
};

const save = async () => {
  try { await invoke('keep', { choice }); } catch (e) { say(e, true); }
};

at('play').onclick = async () => {
  if (busy) return;
  busy = true;
  at('play').disabled = true;
  at('settings').disabled = true;
  at('panel').hidden = true;
  at('bar').hidden = false;
  say('');
  try {
    await invoke('play', { choice });
    const info = await invoke('overview');
    label(info);
    say('Press Play in the Minecraft launcher. The Steelfront profile is already selected.');
  } catch (e) {
    say(String(e), true);
  }
  at('bar').hidden = true;
  at('play').disabled = false;
  at('settings').disabled = false;
  busy = false;
};

listen('step', e => {
  say(e.payload.text);
  at('fill').style.width = `${Math.round(e.payload.part * 100)}%`;
});

at('settings').onclick = () => { at('panel').hidden = !at('panel').hidden; };
at('done').onclick = () => { at('panel').hidden = true; };
at('memory').oninput = e => { choice.memory = Number(e.target.value); show(); };
at('memory').onchange = save;
at('lite').onchange = e => {
  const on = e.target.checked;
  choice = { ...choice, lite: on, shaders: !on, textures: !on, memory: on ? Math.min(choice.memory, 3) : Math.max(choice.memory, 4) };
  show();
  save();
};
at('shaders').onchange = e => { choice.shaders = e.target.checked; save(); };
at('textures').onchange = e => { choice.textures = e.target.checked; save(); };
at('folder').onclick = () => invoke('folder').catch(e => say(String(e), true));
at('small').onclick = () => getCurrentWindow().minimize();
at('close').onclick = () => getCurrentWindow().close();
document.addEventListener('contextmenu', e => e.preventDefault());
document.addEventListener('keydown', e => { if (e.key === 'Escape') at('panel').hidden = true; });

show();
refresh().catch(e => say(String(e), true));
count().catch(() => {});
setInterval(() => count().catch(() => {}), 30000);
