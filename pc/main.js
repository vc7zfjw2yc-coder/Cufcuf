const { app, BrowserWindow, Menu } = require('electron');
const path = require('path');
if (!app.requestSingleInstanceLock()) app.quit();
let win;
app.on('second-instance', () => { if (win) { if (win.isMinimized()) win.restore(); win.focus(); } });
app.whenReady().then(() => {
  Menu.setApplicationMenu(null);
  win = new BrowserWindow({
    width: 1100, height: 760, minWidth: 420, minHeight: 480, show: false,
    title: 'Çuf Çuf Oyun', backgroundColor: '#8fdcf0', icon: path.join(__dirname, 'icon.png')
  });
  win.once('ready-to-show', () => { win.maximize(); win.show(); });
  // F11: tam ekran, Esc: geri
  win.webContents.on('before-input-event', (e, k) => {
    if (k.type !== 'keyDown' || k.isAutoRepeat) return;
    if (k.key === 'F11') { win.setFullScreen(!win.isFullScreen()); e.preventDefault(); }
    if (k.key === 'Escape') { win.webContents.executeJavaScript('geri()'); e.preventDefault(); }
  });
  win.loadFile('index.html');
});
app.on('window-all-closed', () => app.quit());
