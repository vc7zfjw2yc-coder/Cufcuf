const { contextBridge, ipcRenderer } = require('electron');
contextBridge.exposeInMainWorld('kilit', {
  ayar: (acik) => ipcRenderer.send('kilit', !!acik),
  kapat: () => ipcRenderer.send('kapat')
});
