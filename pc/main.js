const { app, BrowserWindow, Menu, ipcMain, globalShortcut } = require('electron');
const path = require('path');
if (!app.requestSingleInstanceLock()) app.quit();
let win, kilitli = false, cikiyor = false;

const one = () => { if (!win || win.isDestroyed()) return; if (win.isMinimized()) win.restore(); win.show(); win.moveTop(); win.focus(); };

// Çocuk kilidi: tam ekran, hep üstte, şifresiz kapanmaz
const TUSLAR = ['Alt+F4', 'Alt+Tab', 'Alt+Esc', 'Super+D', 'Super+E', 'Super+R', 'Super+M', 'Super+Tab', 'Super+S', 'Super+I', 'Super+X', 'CommandOrControl+Esc'];
function kilitle(acik) {
  kilitli = acik;
  win.setKiosk(acik);
  win.setAlwaysOnTop(acik, 'screen-saver');
  win.setMinimizable(!acik);
  globalShortcut.unregisterAll();
  if (acik) { for (const t of TUSLAR) { try { globalShortcut.register(t, one); } catch (e) {} } one(); }
  else win.maximize();
}

app.on('second-instance', one);
app.whenReady().then(() => {
  Menu.setApplicationMenu(null);
  win = new BrowserWindow({
    width: 1100, height: 760, minWidth: 420, minHeight: 480, show: false,
    title: 'Çuf Çuf Oyun', backgroundColor: '#8fdcf0', icon: path.join(__dirname, 'icon.png'),
    webPreferences: { preload: path.join(__dirname, 'preload.js'), devTools: false }
  });
  ipcMain.on('kilit', (e, acik) => kilitle(acik));
  ipcMain.on('kapat', () => { cikiyor = true; app.quit(); });
  win.once('ready-to-show', () => { if (!kilitli) win.maximize(); win.show(); });
  win.on('close', (e) => { if (kilitli && !cikiyor) { e.preventDefault(); win.webContents.executeJavaScript('cikisIste()').catch(() => {}); } });
  win.on('session-end', () => { cikiyor = true; app.exit(0); });   // Windows kapanırken engel olma
  win.on('blur', () => { if (kilitli) setTimeout(() => { if (kilitli) one(); }, 50); });
  setInterval(() => { if (kilitli && !cikiyor && !win.isDestroyed() && !win.isFocused()) one(); }, 700);
  // F11: tam ekran, Esc: geri
  win.webContents.on('before-input-event', (e, k) => {
    if (k.type !== 'keyDown' || k.isAutoRepeat) return;
    if (k.key === 'F11') { if (!kilitli) win.setFullScreen(!win.isFullScreen()); e.preventDefault(); }
    if (k.key === 'Escape') { win.webContents.executeJavaScript('geri()'); e.preventDefault(); }
  });
  win.webContents.on('will-navigate', (e) => e.preventDefault());
  win.webContents.setWindowOpenHandler(() => ({ action: 'deny' }));
  win.loadFile('index.html');
});
app.on('will-quit', () => globalShortcut.unregisterAll());
app.on('window-all-closed', () => app.quit());
