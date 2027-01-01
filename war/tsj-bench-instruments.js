/* Bench presentation delegates live measurements to the GWT instrument owner. */
(function (window, document) {
  'use strict';
  var panel, grip, dial, note, observer, latest, scene = null, state = null;
  // A board owns its placement; menu/retest/flip refreshes do not reset it.
  var placements = new WeakMap();
  // Listed clockwise around the dial, 30 degrees apart, so the arrow keys step one detent.
  var modes = ['NONE', 'DC_VOLTAGE', 'AC_VOLTAGE', 'RESISTANCE', 'CONTINUITY', 'DIODE', 'CAPACITANCE', 'TEMPERATURE', 'DC_CURRENT', 'SCOPE', 'GENERATOR', 'LOGIC'];
  var names = ['Off', 'DC voltage', 'AC voltage RMS', 'Resistance', 'Continuity', 'Diode test', 'Capacitance', 'Temperature', 'DC current', 'Oscilloscope', 'Signal generator', 'Logic probe'];
  var faces = ['OFF', 'V\u2393', 'V~', '\u03A9', '', '', 'CAP', '\u00B0C', 'mA', 'Hz', 'GEN', 'LOGIC'];
  var tips = ['Turn multimeter off', 'DC voltage', 'AC voltage RMS', 'Resistance', 'Continuity', 'Diode test', 'Capacitance',
    'Temperature of the selected part', 'DC current in milliamps', 'Oscilloscope / frequency', 'Signal generator',
    'Logic probe: black on ground, red on a logic point'];
  var angles = modes.map(function (mode, index) { return index * 30 - 150; });
  // Continuity and diode are printed as symbols; text glyphs for them are too small to read.
  var symbols = {
    CONTINUITY: 'M2 7h1M7 4q3 3 0 6M11 2q5 5 0 10M15 0q7 7 0 14',
    DIODE: 'M1 7h6M7 2l8 5-8 5zM15 2v10M15 7h6'
  };
  // Dial centre and label radius, in unscaled case pixels.
  var DIAL_X = 116, DIAL_Y = 234, RING = 86;
  function add(parent, tag, text, cls) {
    var node = document.createElement(tag); node.textContent = text || '';
    if (cls) node.className = cls; parent.appendChild(node); return node;
  }
  function symbol(parent, path) {
    var ns = 'http://www.w3.org/2000/svg', svg = document.createElementNS(ns, 'svg'), line = document.createElementNS(ns, 'path');
    svg.setAttribute('viewBox', '0 0 22 14'); svg.setAttribute('aria-hidden', 'true'); line.setAttribute('d', path);
    svg.appendChild(line); parent.appendChild(svg);
  }
  function control(parent, text, label, callback, cls) {
    var node = add(parent, 'button', text, cls); node.type = 'button';
    node.setAttribute('aria-label', label); node.title = label;
    if (callback) node.addEventListener('click', callback);
    return node;
  }
  function isMeterAvailable() {
    // `ready` is emitted only for a current, semantically settled board.  Do
    // not require an additional presentation field here: older/live refreshes
    // may omit it while the same player session remains ready.
    // A passed job stays on the bench ("keep using this board"), so it keeps its meter.
    return !!(latest && latest.ready &&
      latest.screen === 'WORKBENCH' && !window.tsjWorkbenchOverlayOpen);
  }
  function select(index) {
    if (!isMeterAvailable() || !window.tsjProduct || index < 0 || index >= modes.length) return;
    var result = window.tsjProduct.action(latest.token, 0, 'meter', modes[index], '', '');
    note.textContent = result || 'Click a mode, or turn the dial. Left / right click: red / black probe.';
    sync();
  }
  function sync() {
    if (!panel || !dial) return;
    var scope = panel.getAttribute('data-mode') === 'SCOPE';
    var amps = panel.getAttribute('data-mode') === 'DC_CURRENT';
    var gen = panel.getAttribute('data-mode') === 'GENERATOR';
    var temp = panel.getAttribute('data-mode') === 'TEMPERATURE';
    var text = scope ? 'Black is the ground of both channels. CLICK picks which probe a left click places.'
      : amps ? 'Open the circuit (lift a lead or cut a trace), then probe across the break.'
      : gen ? 'The generator stays on while you use the meter and scope. EXIT GEN goes back.'
      : temp ? 'Click a part, or pick one in Board view, to read its surface temperature.'
      : 'Click a mode, or turn the dial. Left / right click: red / black probe.';
    var noteMode = scope ? 'scope' : amps ? 'amps' : gen ? 'gen' : temp ? 'temp' : 'meter';
    if (note && panel.getAttribute('data-note-mode') !== noteMode) {
      panel.setAttribute('data-note-mode', noteMode); note.textContent = text;
    }
    var index = modes.indexOf(panel.getAttribute('data-mode')); if (index < 0) index = 0;
    var available = isMeterAvailable();
    dial.style.setProperty('--dial-angle', angles[index] + 'deg');
    dial.setAttribute('aria-valuenow', String(index)); dial.setAttribute('aria-valuetext', names[index]);
    dial.setAttribute('aria-disabled', String(!available));
    var off = panel.querySelector('.tsj-meter-off');
    off.disabled = !available;
    off.setAttribute('aria-pressed', String(index === 0));
    Array.prototype.forEach.call(panel.querySelectorAll('.tsj-meter-position[data-instrument-mode]'), function (button) {
      button.disabled = !available;
      button.setAttribute('aria-pressed', String(button.getAttribute('data-instrument-mode') === modes[index]));
    });
  }
  function style(name, value) {
    if (panel.style[name] !== value) panel.style[name] = value;
  }
  function geometry() {
    if (!scene || !scene.canvas.isConnected) return null;
    var r = scene.canvas.getBoundingClientRect(), c = scene.view;
    var rx = r.width / scene.canvas.width, ry = r.height / scene.canvas.height;
    var dock = document.querySelector('.tsj-workbench-toolbar-host');
    var top = dock ? dock.getBoundingClientRect().bottom : 0;
    var bounds = {
      left: Math.max(8, r.left + c.area.x * rx + 12),
      top: Math.max(top + 8, r.top + c.area.y * ry + 12),
      right: Math.min(window.innerWidth - 12, r.left + (c.area.x + c.area.width) * rx - 16),
      bottom: Math.min(window.innerHeight - 14, r.top + (c.area.y + c.area.height) * ry - 18)
    };
    if (window.tsjTrayDrawer && window.tsjTrayDrawer.top !== null)
      bounds.bottom = Math.min(bounds.bottom, window.tsjTrayDrawer.top - 10);
    if (!(rx > 0 && ry > 0 && c.scale > 0 && bounds.right > bounds.left && bounds.bottom > bounds.top)) return null;
    // The camera determines physical size. Viewport and drawer bounds clip
    // presentation only; they must never resize or relocate bench furniture.
    var cameraScale = c.scale * Math.min(rx, ry);
    // Home is the board-relative case envelope; CSS uses a 252px-wide case.
    // The same physical envelope participates in GWT bench fitting and drag mapping.
    var scale = cameraScale * c.home.width / 252;
    return { rect: r, rx: rx, ry: ry, bounds: bounds, scale: scale,
      width: c.home.width * cameraScale, height: c.home.height * cameraScale };
  }
  function toWorld(clientX, clientY, g) {
    var c = scene.view;
    return { x: ((clientX - g.rect.left) / g.rx - c.x) / c.scale,
      y: ((clientY - g.rect.top) / g.ry - c.y) / c.scale };
  }
  function layout() {
    if (!panel) return;
    var g = geometry(), visible = !!(g && latest && latest.hasBoard && latest.screen !== 'MENU');
    var visibility = String(visible);
    if (panel.getAttribute('data-bench-visible') !== visibility) panel.setAttribute('data-bench-visible', visibility);
    if (!g || !state) { finishDrag(); return; }
    var c = scene.view;
    if (!state.position) state.position = { x: c.home.x, y: c.home.y };
    var x = g.rect.left + (c.x + state.position.x * c.scale) * g.rx;
    var y = g.rect.top + (c.y + state.position.y * c.scale) * g.ry;
    // Never write placement during projection. Going out of view is normal:
    // pan/zoom back and the meter is exactly where the player left it.
    // Clip in unscaled case coordinates, including hit testing. Negative
    // insets retain the contact shadow where there is room on the bench.
    var clip = [(g.bounds.top - y) / g.scale,
      (x + g.width - g.bounds.right) / g.scale,
      (y + g.height - g.bounds.bottom) / g.scale,
      (g.bounds.left - x) / g.scale];
    style('clipPath', 'inset(' + clip.map(function (edge) {
      return Math.max(-12, edge).toFixed(3) + 'px';
    }).join(' ') + ')');
    // The native widget keeps its GWT parent/handlers. Absolute coordinates are
    // converted from the canvas into that containing block, never window-fixed.
    var parent = panel.offsetParent, pr = parent ? parent.getBoundingClientRect() : {left:0, top:0};
    var px = pr.left + (parent ? parent.clientLeft - parent.scrollLeft : -window.scrollX);
    var py = pr.top + (parent ? parent.clientTop - parent.scrollTop : -window.scrollY);
    style('left', (x - px).toFixed(3) + 'px'); style('top', (y - py).toFixed(3) + 'px');
    style('right', 'auto'); style('bottom', 'auto');
    var scaleText = String(g.scale);
    if (panel.style.getPropertyValue('--meter-scale') !== scaleText) panel.style.setProperty('--meter-scale', scaleText);
    panel.setAttribute('data-bench-world-x', String(state.position.x));
    panel.setAttribute('data-bench-world-y', String(state.position.y));
  }
  function moveWorld(x, y) {
    if (!state || !isFinite(x) || !isFinite(y)) return;
    state.position = { x: x, y: y }; layout();
  }
  function resize() { finishDrag(); layout(); }
  function finishDrag(event) {
    if (!state || !state.drag) return;
    if (event && event.pointerId !== undefined && event.pointerId !== state.drag.id) return;
    var id = state.drag.id; state.drag = null; grip.classList.remove('is-dragging');
    if (grip.hasPointerCapture && grip.hasPointerCapture(id)) grip.releasePointerCapture(id);
  }
  function beginDrag(event) {
    if (event.button !== 0 || event.isPrimary === false || !state || state.drag ||
        !latest || latest.screen !== 'WORKBENCH' || window.tsjWorkbenchOverlayOpen) return;
    var g = geometry(); if (!g) return;
    event.preventDefault(); event.stopPropagation(); grip.focus({preventScroll:true});
    var pointer = toWorld(event.clientX, event.clientY, g);
    state.drag = { id: event.pointerId, x: pointer.x - state.position.x, y: pointer.y - state.position.y };
    // Window listeners also cover browsers/devices that cannot capture this pointer.
    try { grip.setPointerCapture(event.pointerId); } catch (unavailable) { /* Window fallback. */ }
    grip.classList.add('is-dragging');
  }
  function dragMove(event) {
    if (!state || !state.drag || state.drag.id !== event.pointerId) return;
    if (window.tsjWorkbenchOverlayOpen) { finishDrag(); return; }
    var g = geometry(); if (!g) { finishDrag(); return; }
    event.preventDefault(); event.stopPropagation();
    var pointer = toWorld(event.clientX, event.clientY, g);
    moveWorld(pointer.x - state.drag.x, pointer.y - state.drag.y);
  }
  function build(found) {
    panel = found; panel.classList.add('tsj-bench-meter');
    // Let the native GWT-owned widget paint into the bench without reparenting it.
    var dock = panel.closest('.tsj-workbench-top-dock');
    if (dock && dock.parentElement) dock.parentElement.classList.add('tsj-bench-dock-layer');
    panel.setAttribute('role', 'group'); panel.setAttribute('aria-label', 'Workbench meter and oscilloscope');
    var cell = panel.querySelector('tbody > tr > td');
    grip = control(cell, 'TSJ MM-90', 'Move multimeter: drag, or use arrow keys. Home resets its position.', null, 'tsj-meter-grip');
    add(cell, 'span', 'DIGITAL MULTIMETER', 'tsj-meter-brand');
    var extras = add(cell, 'div', '', 'tsj-meter-extras');
    [['HOLD','Hold'], ['RANGE','Manual range'], ['MIN/MAX','Minimum / maximum'], ['%','Duty cycle']].forEach(function (item) {
      var b = control(extras, item[0], item[1] + ' / not implemented', null, 'tsj-meter-placeholder'); b.disabled = true;
    });
    var light = control(extras, 'LIGHT', 'Toggle meter backlight', function () {
      var on = !panel.classList.contains('is-backlit'); panel.classList.toggle('is-backlit', on);
      light.setAttribute('aria-pressed', String(on));
    }, 'tsj-meter-light'); light.setAttribute('aria-pressed', 'false');
    var ring = add(cell, 'div', '', 'tsj-meter-ring');
    dial = add(ring, 'div', '', 'tsj-meter-dial'); dial.tabIndex = 0;
    dial.setAttribute('role', 'slider'); dial.setAttribute('aria-label', 'Meter and oscilloscope function selector');
    dial.setAttribute('aria-valuemin', '0'); dial.setAttribute('aria-valuemax', String(modes.length - 1));
    dial.setAttribute('aria-orientation', 'horizontal');
    add(dial, 'span', '', 'tsj-meter-knob');
    modes.forEach(function (mode, index) {
      var radians = angles[index] * Math.PI / 180;
      var tick = add(ring, 'span', '', 'tsj-meter-tick');
      tick.style.left = (DIAL_X + 57 * Math.sin(radians)).toFixed(1) + 'px';
      tick.style.top = (DIAL_Y - 57 * Math.cos(radians)).toFixed(1) + 'px';
      var b = control(ring, faces[index], tips[index], function () { select(index); },
        'tsj-meter-position' + (index === 0 ? ' tsj-meter-off' : ''));
      b.style.left = (DIAL_X + RING * Math.sin(radians)).toFixed(1) + 'px';
      b.style.top = (DIAL_Y - RING * Math.cos(radians)).toFixed(1) + 'px';
      if (index) b.setAttribute('data-instrument-mode', mode);
      if (symbols[mode]) symbol(b, symbols[mode]);
    });
    var jacks = add(cell, 'div', '', 'tsj-meter-jacks');
    [['mA','current'], ['COM','common'], ['V \u03A9','volts']].forEach(function (item) {
      var jack = add(jacks, 'span', '', 'tsj-meter-jack ' + item[1]); jack.setAttribute('aria-hidden', 'true');
      add(jack, 'i', '', 'tsj-meter-socket');
      if (item[1] !== 'current') add(jack, 'i', '', 'tsj-meter-plug');
      add(jack, 'b', item[0]);
    });
    note = add(cell, 'p', 'Click a mode, or turn the dial. Left / right click: red / black probe.', 'tsj-meter-note');
    note.setAttribute('role', 'status');
    grip.addEventListener('pointerdown', beginDrag);
    window.addEventListener('pointermove', dragMove, true);
    ['pointerup', 'pointercancel'].forEach(function (name) { window.addEventListener(name, finishDrag, true); });
    grip.addEventListener('lostpointercapture', finishDrag);
    grip.addEventListener('blur', function () { finishDrag(); });
    dial.addEventListener('pointerdown', function (event) {
      if (event.button !== 0) return; event.preventDefault(); dial.focus();
      var r = dial.getBoundingClientRect(), x = event.clientX-r.left-r.width/2, y=event.clientY-r.top-r.height/2;
      var angle = Math.atan2(x, -y) * 180 / Math.PI, index = 0, best = 361;
      angles.forEach(function (a, i) { var delta = Math.abs(((angle-a+540)%360)-180); if(delta<best){best=delta;index=i;} });
      select(index);
    });
    document.addEventListener('keydown', function (event) {
      if (!panel.contains(event.target) || window.tsjWorkbenchOverlayOpen) return;
      var index = Math.max(0, modes.indexOf(panel.getAttribute('data-mode'))), handled = false;
      if (event.target === dial) {
        if (event.key === 'ArrowRight' || event.key === 'ArrowUp') { select((index+1)%modes.length); handled=true; }
        if (event.key === 'ArrowLeft' || event.key === 'ArrowDown') { select((index+modes.length-1)%modes.length); handled=true; }
        if (event.key === 'Home') { select(0); handled=true; }
        if (event.key === 'End') { select(modes.length - 1); handled=true; }
      } else if (event.target === grip) {
        if (event.key === 'Escape') { finishDrag(); handled=true; }
        if (event.key === 'Home' && state) { finishDrag(); state.position=null; layout(); handled=true; }
        var delta = event.shiftKey ? 5 : 20, g = geometry();
        if (/^Arrow(Left|Right|Up|Down)$/.test(event.key) && state && g) {
          finishDrag();
          moveWorld(state.position.x+(event.key==='ArrowRight'?delta:event.key==='ArrowLeft'?-delta:0)/(scene.view.scale*g.rx),
            state.position.y+(event.key==='ArrowDown'?delta:event.key==='ArrowUp'?-delta:0)/(scene.view.scale*g.ry)); handled=true;
        }
      }
      if ((event.key === 'Enter' || event.key === ' ') && event.target.tagName === 'BUTTON') {
        if (!event.repeat && !event.target.disabled) event.target.click(); handled=true;
      }
      if (handled) event.preventDefault(); event.stopImmediatePropagation();
    }, true);
    ['click','dblclick','contextmenu','pointerdown','pointerup','pointermove','mousedown','mouseup','mousemove','wheel','keyup','keypress'].forEach(function (name) {
      panel.addEventListener(name, function (event) { event.stopPropagation(); });
    });
    if (window.MutationObserver) {
      observer = new window.MutationObserver(sync);
      observer.observe(panel, { attributes: true, attributeFilter: ['data-mode'] });
    }
    window.addEventListener('resize', resize); window.addEventListener('scroll', layout, true);
    window.addEventListener('blur', function () { finishDrag(); });
    document.addEventListener('visibilitychange', function () { if (document.hidden) finishDrag(); });
    layout();
  }
  window.tsjBenchInstruments = {
    mount: function (snapshot) {
      latest = snapshot;
      var found = document.querySelector('.tsj-meter-panel');
      if (!found) return;
      if (!panel) build(found);
      if (snapshot.screen !== 'WORKBENCH' || window.tsjWorkbenchOverlayOpen) finishDrag();
      sync(); layout();
    },
    project: function (owner, canvas, view) {
      if (!scene || scene.owner !== owner) {
        finishDrag(); state = placements.get(owner);
        if (!state) { state = { position: null, drag: null }; placements.set(owner, state); }
      }
      scene = { owner: owner, canvas: canvas, view: view };
      if (window.tsjWorkbenchOverlayOpen) finishDrag();
      layout();
    },
    suspend: function (owner) {
      if (scene && scene.owner === owner) { finishDrag(); scene = null; layout(); }
    }
  };
}(window, document));
