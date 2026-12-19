(function (global) {
  "use strict";

  const STORAGE_KEY_PLUGINS = "streaxxio.plugins.v1";
  const STORAGE_KEY_DOWNLOADS = "streaxxio.downloads.v1";

  const hasCap = () => Boolean(global.Capacitor && global.Capacitor.Plugins);
  const prefs = () => (hasCap() ? global.Capacitor.Plugins.Preferences : null);
  const fs = () => (hasCap() ? global.Capacitor.Plugins.Filesystem : null);

  async function sha256Hex(buffer) {
    const digest = await crypto.subtle.digest("SHA-256", buffer);
    return [...new Uint8Array(digest)]
      .map((b) => b.toString(16).padStart(2, "0"))
      .join("");
  }

  async function loadInstalledPlugins() {
    const p = prefs();
    if (p) {
      const { value } = await p.get({ key: STORAGE_KEY_PLUGINS });
      return value ? JSON.parse(value) : [];
    }
    return JSON.parse(localStorage.getItem(STORAGE_KEY_PLUGINS) || "[]");
  }

  async function saveInstalledPlugins(list) {
    const p = prefs();
    const raw = JSON.stringify(list);
    if (p) await p.set({ key: STORAGE_KEY_PLUGINS, value: raw });
    else localStorage.setItem(STORAGE_KEY_PLUGINS, raw);
  }

  async function fetchRepoManifest(repoUrl) {
    const res = await fetch(repoUrl, { cache: "no-store" });
    if (!res.ok) throw new Error(`Repo fetch failed (${res.status})`);
    const data = await res.json();
    if (!Array.isArray(data.plugins)) throw new Error("Invalid plugin repo schema (expected { plugins: [...] })");
    return data.plugins;
  }

  async function installOrUpdatePlugin(pluginMeta) {
    let catalog = [];
    if (pluginMeta.catalogUrl) {
      const res = await fetch(pluginMeta.catalogUrl, { cache: "no-store" });
      if (!res.ok) throw new Error(`Plugin catalog fetch failed (${res.status})`);
      const buf = await res.arrayBuffer();
      if (pluginMeta.sha256) {
        const actual = await sha256Hex(buf);
        if (actual.toLowerCase() !== pluginMeta.sha256.toLowerCase()) {
          throw new Error("Plugin SHA-256 mismatch; install aborted");
        }
      }
      catalog = JSON.parse(new TextDecoder().decode(buf));
    }

    const current = await loadInstalledPlugins();
    const entry = {
      id: pluginMeta.id,
      name: pluginMeta.name,
      version: pluginMeta.version || "1.0.0",
      repoUrl: pluginMeta.repoUrl || "",
      lang: pluginMeta.lang || "English",
      flag: pluginMeta.flag || "🌐",
      note: pluginMeta.note || "Remote JSON repository plugin.",
      offlineAllowed: pluginMeta.offlineAllowed !== false,
      reliability: typeof pluginMeta.reliability === "number" ? pluginMeta.reliability : 85,
      installed: true,
      browse: true,
      updatedAt: Date.now(),
      catalog: Array.isArray(catalog) ? catalog : (catalog.items || [])
    };

    const next = current.filter((x) => x.id !== pluginMeta.id).concat(entry);
    await saveInstalledPlugins(next);
    return entry;
  }

  async function checkPluginUpdates(installed) {
    const updates = [];
    for (const p of installed) {
      if (!p.repoUrl) continue;
      try {
        const remoteList = await fetchRepoManifest(p.repoUrl);
        const remote = remoteList.find((r) => r.id === p.id);
        if (remote && remote.version && remote.version !== p.version) {
          updates.push(Object.assign({}, remote, { repoUrl: p.repoUrl }));
        }
      } catch (e) {
        console.warn("Update check failed for", p.id, e);
      }
    }
    return updates;
  }

  function attachSourceToVideo(videoEl, url, hlsInstanceRef) {
    if (hlsInstanceRef.current) {
      hlsInstanceRef.current.destroy();
      hlsInstanceRef.current = null;
    }
    if (!url) return false;
    const isHls = /\.m3u8(\?|$)/i.test(url);
    if (isHls && global.Hls && global.Hls.isSupported()) {
      const hls = new global.Hls({ enableWorker: true });
      hls.loadSource(url);
      hls.attachMedia(videoEl);
      hlsInstanceRef.current = hls;
      return true;
    }
    videoEl.src = url;
    return true;
  }

  async function downloadMediaFile({ id, title, url, poster, offlineAllowed, onProgress }) {
    if (offlineAllowed === false) {
      throw new Error("Provider does not authorize offline downloads for this title");
    }
    if (!url) {
      throw new Error("No direct media URL available to download");
    }
    const res = await fetch(url);
    if (!res.ok || !res.body) throw new Error(`Download failed (${res.status})`);

    const total = Number(res.headers.get("content-length") || 0);
    const reader = res.body.getReader();
    const chunks = [];
    let received = 0;

    while (true) {
      const { done, value } = await reader.read();
      if (done) break;
      chunks.push(value);
      received += value.length;
      if (onProgress && total) onProgress(Math.round((received / total) * 100));
    }

    const merged = new Uint8Array(received);
    let offset = 0;
    for (const c of chunks) {
      merged.set(c, offset);
      offset += c.length;
    }

    const ext = /\.mp4(\?|$)/i.test(url) ? "mp4" : "bin";
    const fileName = `streaxxio_${String(id).replace(/[^a-zA-Z0-9_-]/g, "_")}.${ext}`;
    let localUri = "";

    const filesystem = fs();
    if (filesystem && global.Capacitor.isNativePlatform()) {
      let binary = "";
      for (let i = 0; i < merged.length; i += 0x8000) {
        binary += String.fromCharCode.apply(null, merged.subarray(i, i + 0x8000));
      }
      const saved = await filesystem.writeFile({
        path: `downloads/${fileName}`,
        data: btoa(binary),
        directory: "DATA",
        recursive: true
      });
      localUri = saved.uri;
    } else {
      const blob = new Blob([merged], { type: "video/mp4" });
      localUri = URL.createObjectURL(blob);
    }

    const existing = await loadDownloads();
    const record = { id, title, poster: poster || "", localUri, sizeBytes: received, savedAt: Date.now() };
    await saveDownloads(existing.filter((d) => d.id !== id).concat(record));
    return record;
  }

  async function loadDownloads() {
    const p = prefs();
    if (p) {
      const { value } = await p.get({ key: STORAGE_KEY_DOWNLOADS });
      return value ? JSON.parse(value) : [];
    }
    return JSON.parse(localStorage.getItem(STORAGE_KEY_DOWNLOADS) || "[]");
  }

  async function removeDownload(id) {
    const list = await loadDownloads();
    const next = list.filter((d) => d.id !== id);
    await saveDownloads(next);
    return next;
  }

  async function saveDownloads(list) {
    const p = prefs();
    const raw = JSON.stringify(list);
    if (p) await p.set({ key: STORAGE_KEY_DOWNLOADS, value: raw });
    else localStorage.setItem(STORAGE_KEY_DOWNLOADS, raw);
  }

  global.StreaxxioCore = {
    loadInstalledPlugins,
    fetchRepoManifest,
    installOrUpdatePlugin,
    checkPluginUpdates,
    attachSourceToVideo,
    downloadMediaFile,
    loadDownloads,
    removeDownload
  };
})(window);
