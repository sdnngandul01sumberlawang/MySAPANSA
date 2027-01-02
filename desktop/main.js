const { app, BrowserWindow, Menu, dialog, shell, net } = require('electron');
const path = require('path');
const HOME = 'https://mysapansa.blogspot.com/';
const PAGE = 'https://github.com/sdnngandul01sumberlawang/MySAPANSA/releases';
const API = 'https://api.github.com/repos/sdnngandul01sumberlawang/MySAPANSA/releases/latest';

const newer = (a, b) => a.localeCompare(b, undefined, { numeric: true }) > 0;

async function checkUpdate(win) {
  try {
    const res = await net.fetch(API, { headers: { 'User-Agent': 'MySAPANSA' } });
    if (!res.ok) return;
    const tag = (await res.json()).tag_name.replace(/[^\d.]/g, '').replace(/\.$/, '');
    if (!newer(tag, app.getVersion())) return;
    const { response } = await dialog.showMessageBox(win, {
      message: `MySAPANSA versi ${tag} sudah tersedia.`, buttons: ['Unduh', 'Nanti'], cancelId: 1 });
    if (response === 0) shell.openExternal(PAGE);
  } catch { /* tanpa internet: lewati */ }
}

app.whenReady().then(() => {
  const win = new BrowserWindow({ width: 1200, height: 800, show: false, backgroundColor: '#000000',
    icon: path.join(__dirname, 'build/icon.png') });
  const splash = new BrowserWindow({ width: 720, height: 600, frame: false, backgroundColor: '#000000' });
  splash.loadFile('splash.html');
  const started = Date.now();
  let shown = false;
  const show = () => {
    if (shown) return;
    shown = true;
    setTimeout(() => { win.show(); if (!splash.isDestroyed()) splash.destroy(); checkUpdate(win); },
      Math.max(0, 2500 - (Date.now() - started)));
  };
  win.webContents.once('did-finish-load', show);
  win.webContents.once('did-fail-load', show);
  setTimeout(show, 12000);

  const items = [
    { label: 'Kembali', accelerator: 'Alt+Left', click: () => win.webContents.navigationHistory.goBack() },
    { label: 'Refresh', accelerator: 'F5', click: () => win.loadURL(win.webContents.getURL() || HOME) },
    { label: 'Update', click: () => shell.openExternal(PAGE) },
    { label: 'Keluar', click: () => win.close() }
  ];
  // macOS hanya menampilkan menu yang bersubmenu, dan butuh menu Edit untuk salin/tempel.
  Menu.setApplicationMenu(Menu.buildFromTemplate(process.platform === 'darwin'
    ? [{ label: 'MySAPANSA', submenu: items }, { role: 'editMenu' }]
    : items));
  win.on('close', (e) => {
    const answer = dialog.showMessageBoxSync(win, {
      message: 'Apakah Anda ingin keluar?', buttons: ['Keluar', 'Tidak'], cancelId: 1 });
    if (answer === 1) e.preventDefault();
  });
  win.loadURL(HOME);
});
app.on('window-all-closed', () => app.quit());
