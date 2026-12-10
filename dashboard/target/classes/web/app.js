(function () {
  'use strict';
  var MIB = 1024 * 1024;
  var POLL_MS = 2000;

  function el(id) { return document.getElementById(id); }
  function mib(bytes) { return (bytes / MIB).toFixed(1) + ' MiB'; }

  function draw(canvasId, values, color, maxValue) {
    var canvas = el(canvasId);
    var ctx = canvas.getContext('2d');
    var w = canvas.width, h = canvas.height;
    ctx.clearRect(0, 0, w, h);
    if (values.length < 2) { return; }
    var top = maxValue > 0 ? maxValue : Math.max.apply(null, values) * 1.1 || 1;
    ctx.strokeStyle = color;
    ctx.lineWidth = 2;
    ctx.beginPath();
    values.forEach(function (v, i) {
      var x = (i / (values.length - 1)) * (w - 4) + 2;
      var y = h - 2 - (Math.min(v, top) / top) * (h - 4);
      if (i === 0) { ctx.moveTo(x, y); } else { ctx.lineTo(x, y); }
    });
    ctx.stroke();
  }

  function render(history) {
    var ok = history.filter(function (s) { return s.connected; });
    var last = history[history.length - 1];
    var banner = el('banner');
    banner.className = 'banner hidden';
    if (!last) { return; }
    if (!last.connected) {
      el('status').textContent = 'Not connected to the JVM (' + (last.error || 'unknown') + '). Retrying...';
      banner.className = 'banner warn';
      banner.textContent = 'JMX connection lost';
      return;
    }
    el('status').textContent = 'Connected. Last sample: ' + new Date(last.timestamp).toLocaleTimeString();
    el('heap').textContent = mib(last.heap.used) + ' / ' + (last.heap.max > 0 ? mib(last.heap.max) : 'no max');
    if (last.metaspace) {
      var m = last.metaspace;
      el('meta').textContent = mib(m.used) + (m.max > 0
        ? ' / ' + mib(m.max) + ' (' + m.percent.toFixed(1) + '%)' : ' (uncapped)');
      if (m.alert) {
        banner.className = 'banner';
        banner.textContent = 'Metaspace at ' + m.percent.toFixed(1) + '% of its limit';
      }
    }
    el('threads').textContent = String(last.threads);
    el('classes').textContent = String(last.classes);
    el('gc').textContent = last.gc.map(function (g) {
      return g.name + ': ' + g.count + ' runs, ' + g.timeMs + ' ms';
    }).join('; ');

    draw('heapChart', ok.map(function (s) { return s.heap.used / MIB; }), '#0969da', 0);
    var capped = last.metaspace && last.metaspace.max > 0 ? last.metaspace.max / MIB : 0;
    draw('metaChart', ok.map(function (s) { return s.metaspace ? s.metaspace.used / MIB : 0; }), '#8250df', capped);
  }

  function poll() {
    fetch('/api/history', { cache: 'no-store' })
      .then(function (r) { return r.json(); })
      .then(render)
      .catch(function () { el('status').textContent = 'Dashboard server unreachable'; });
  }

  poll();
  setInterval(poll, POLL_MS);
})();
