// Derlemede çalışır, programa girmez: kilit gerçekten kapanmayı engelliyor mu?
const { app, BrowserWindow } = require('electron');
const os = require('os'), path = require('path'), fs = require('fs');
app.setPath('userData', fs.mkdtempSync(path.join(os.tmpdir(), 'cufcuf-test-')));
require('./main.js');
const bekle = (ms) => new Promise((r) => setTimeout(r, ms));
const son = (k, m) => { console.log(m); app.exit(k); };
app.whenReady().then(async () => {
  await bekle(6000);
  const w = BrowserWindow.getAllWindows()[0], js = (c) => w.webContents.executeJavaScript(c);
  const yaz = (p) => js(`for(const d of '${p}')document.querySelector('[data-d="'+d+'"]').click()`);
  await js(`document.querySelector('#kl').click()`); await yaz('4826'); await yaz('4826'); await bekle(1500);
  if (!w.isKiosk() || !w.isAlwaysOnTop()) return son(1, 'HATA: kilit acilmadi');
  w.close(); await bekle(1000);
  if (w.isDestroyed()) return son(1, 'HATA: sifresiz kapandi');
  if (await js(`document.querySelector('#pin').hidden`)) return son(1, 'HATA: sifre sorulmadi');
  const x = new BrowserWindow({ width: 300, height: 200 }); x.focus(); await bekle(1800);
  const geriGeldi = w.isFocused(); x.destroy();
  if (!geriGeldi) return son(1, 'HATA: baska pencereden geri donmedi');
  await yaz('1111'); if (!(await js(`document.querySelector('#pm').hidden`))) return son(1, 'HATA: yanlis sifre gecti');
  await yaz('4826'); if (await js(`document.querySelector('#pm').hidden`)) return son(1, 'HATA: dogru sifre gecmedi');
  await js(`document.querySelectorAll('#pm button')[1].click()`); await bekle(1000);
  if (w.isKiosk() || w.isAlwaysOnTop()) return son(1, 'HATA: kilit kapanmadi');
  son(0, 'KILIT TESTI GECTI');
}).catch((e) => son(1, 'HATA: ' + e));
