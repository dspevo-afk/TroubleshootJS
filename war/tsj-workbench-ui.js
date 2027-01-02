/* Product presentation only. CircuitJS owns sessions, inventory and electrical truth. */
(function (window, document) {
  'use strict';
  var shell, overlay, dialog, content, heading, closeButton, modalStatus, shellStatus;
  var bridge, snapshot, discovery, backgroundObserver, queued = false;
  var auxiliary = '', renderedKey = '', lease = null, returnFocus = null, auxiliaryFocus = null;
  // What the player last chose in the job form; the menu is rebuilt after each board.
  var menuDraft = { profile: '', family: '', seed: '0', exactOpen: false };
  // The pasted circuit and what its author says about it, kept while the menu is rebuilt.
  var importDraft = { open: false, text: '', loads: [], expect: {} };
  // What an output can be said to do; the last two need a capacitor.
  var importBehaviors = [['0', 'is off'], ['1', 'is on'], ['d', 'comes on after a moment'],
    ['b', 'comes on for a moment, then goes off']];
  var sampleCircuit = [
    '$ 1 0.000005 10.2 50 5 43 5e-11',
    'v 96 256 96 96 0 0 40 9 0 0 0.5',
    's 96 96 192 96 0 0 false',
    'w 192 96 288 96 0',
    'r 288 96 288 160 0 1000',
    '162 288 160 288 256 2 default-led 1 0 0 0.01',
    'r 192 96 192 256 0 470',
    'w 96 256 192 256 0',
    'w 192 256 288 256 0',
    'g 96 256 96 288 0'
  ].join('\n');
  var savedContent = null, savedStart = null;
  var background = [], controls = {}, shopRows = [], shopCategories = [], shopSignature = '', shopCategory = '';
  var localMessage = '', settingsNotice = '', serial = 0, progressTimer = null;
  var toolbarHost = null, toolbarObserver = null, toolbarQueued = false, nativeTools = [];
  var sessionRead = null, sessionDownload = null, sessionSaving = false, sessionHistoryView = null;
  var sessionFileLimit = 2 * 1024 * 1024;
  var listeners = [], toolbarClasses = [], renderTimer = null, toolbarTimer = null;
  var queuedOwner = null, bodyClassWasPresent = false, savedScreenAttribute = null;
  var settingsKey = 'tsj.presentation.v1';
  var settings = { version: 1, highContrast: false, largeText: false, reducedMotion: false };

  function ownsBridge(owner) {
    return !!owner && bridge === owner && window.tsjProduct === owner &&
      typeof owner.available === 'function' && owner.available() === true;
  }
  function privateSession() { return snapshot && snapshot.privateQualification === true; }
  function sessionPersistence() { return !privateSession() || snapshot.sessionPersistenceAvailable === true; }
  function listen(node, name, callback, capture) {
    var owner = bridge;
    var guarded = function (event) {
      if (ownsBridge(owner) && (node === window || node === document || node.isConnected)) callback(event);
    };
    node.addEventListener(name, guarded, !!capture);
    // Removed UI controls collect normally; only listeners on surviving owners
    // need explicit registration/removal. Retained detached controls stay inert.
    if (node === window || node === document || name === 'beforetoggle')
      listeners.push({ node: node, name: name, callback: guarded, capture: !!capture });
  }
  function removeListeners(node) {
    listeners = listeners.filter(function (item) {
      if (node && item.node !== node) return true;
      item.node.removeEventListener(item.name, item.callback, item.capture); return false;
    });
  }
  function toolbarClass(node, name, present) {
    if (!toolbarClasses.some(function (item) { return item.node === node && item.name === name; }))
      toolbarClasses.push({ node: node, name: name, present: node.classList.contains(name) });
    node.classList.toggle(name, present);
  }
  function revealInsideScrollport(port, target) {
    if (!port || !target || !port.contains(target) || !port.isConnected || !target.isConnected) return;
    var bounds = port.getBoundingClientRect(), targetBounds = target.getBoundingClientRect();
    var clientWidth = port.clientWidth, current = port.scrollLeft;
    if (!(clientWidth > 0) || !isFinite(bounds.left) || !isFinite(targetBounds.left) ||
        !isFinite(targetBounds.right) || !isFinite(current)) return;
    var margin = 4, visibleLeft = bounds.left + port.clientLeft + margin;
    var visibleRight = bounds.left + port.clientLeft + clientWidth - margin, delta = 0;
    if (targetBounds.left < visibleLeft) delta = targetBounds.left - visibleLeft;
    else if (targetBounds.right > visibleRight) delta = targetBounds.right - visibleRight;
    if (!delta) return;
    var maximum = Math.max(0, port.scrollWidth - clientWidth);
    var next = Math.max(0, Math.min(maximum, current + delta));
    if (next !== current) port.scrollLeft = next;
  }
  function revealFocusedToolbarControl(target) {
    if (!target || target.nodeType !== 1 || typeof target.closest !== 'function') return;
    // Pointer focus can arrive during pointerdown. Moving its target before
    // pointerup can lose the click, so only reveal controls the browser marks
    // as keyboard/programmatic focus-visible.
    try { if (!target.matches(':focus-visible')) return; }
    catch (ignore) { return; }
    if (target.closest('.tsj-meter-panel, .tsj-bench-meter, .tsj-native-popover')) return;
    if (shell && shell.isConnected && shell.contains(target)) {
      revealInsideScrollport(shell, target); return;
    }
    var ribbon = toolbarHost && toolbarHost.isConnected && toolbarHost.contains(target) &&
      target.closest('.tsj-workbench-toolbar-host') === toolbarHost && toolbarHost.tBodies[0];
    if (ribbon) revealInsideScrollport(ribbon, target);
  }
  function element(tag, text, className) {
    var node = document.createElement(tag);
    if (text !== undefined) node.textContent = text;
    if (className) node.className = className;
    return node;
  }
  function append(parent, tag, text, className) {
    var node = element(tag, text, className); parent.appendChild(node); return node;
  }
  function button(parent, text, callback, className) {
    var node = append(parent, 'button', text, className || 'tsj-product-button');
    node.type = 'button'; listen(node, 'click', callback); return node;
  }
  function icon(parent, name) {
    // Local, decorative interface glyphs never introduce additional controls.
    var paths = {
      board: 'M7 3H4V21H20V3H17 M8 3H16V9H8Z M8 15H12V19H8Z M16 13V18H20 M4 11H8',
      menu: 'M4 6H20 M4 12H20 M4 18H20',
      shop: 'M4 9V20H20V9 M3 9L5 3H19L21 9 M3 9Q6 13 9 9Q12 13 15 9Q18 13 21 9 M9 20V15H15V20',
      resources: 'M12 5Q7 2 3 4V20Q7 18 12 21Q17 18 21 20V4Q17 2 12 5V21',
      settings: 'M4 6H20 M4 12H20 M4 18H20 M8 3V9 M16 9V15 M10 15V21',
      retest: 'M20 8A9 9 0 1 1 16 4 M8 11L12 15L21 5',
      power: 'M9 3V8 M15 3V8 M7 8H17V11A5 5 0 0 1 7 11Z M12 16V21',
      view: 'M3 8V3H8 M16 3H21V8 M21 16V21H16 M8 21H3V16 M8 12H16 M12 8V16',
      ticket: 'M8 5H5V21H19V5H16 M8 3H16V7H8Z M8 12H16 M8 16H14',
      component: 'M7 7H17V17H7Z M9 3V7 M15 3V7 M9 17V21 M15 17V21 M3 9H7 M3 15H7 M17 9H21 M17 15H21',
      parts: 'M3 7H21V20H3Z M3 7L6 3H18L21 7 M9 7V11H15V7'
    };
    var svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
    svg.setAttribute('viewBox', '0 0 24 24'); svg.setAttribute('class', 'tsj-ui-icon');
    svg.setAttribute('aria-hidden', 'true'); svg.setAttribute('focusable', 'false');
    var path = document.createElementNS('http://www.w3.org/2000/svg', 'path');
    if (parent.tagName === 'BUTTON') {
      var label = parent.textContent;
      parent.replaceChildren(element('span', label, 'tsj-button-label'));
      if (!parent.hasAttribute('aria-label')) parent.setAttribute('aria-label', label);
      if (!parent.title) parent.title = label;
    }
    path.setAttribute('d', paths[name]); svg.appendChild(path); parent.insertBefore(svg, parent.firstChild);
  }
  function setText(node, value) {
    value = value || '';
    if (node && node.textContent !== value) node.textContent = value;
  }
  function field(parent, title, tag) {
    var label = append(parent, 'label', title, 'tsj-product-field');
    var input = append(label, tag || 'input');
    input.id = 'tsj-product-field-' + (++serial);
    return input;
  }
  function readOnly(parent, title, value) {
    var input = field(parent, title, 'textarea');
    input.readOnly = true; input.rows = 2; input.value = value || 'No board selected.';
    input.spellcheck = false; return input;
  }
  function status(message) {
    localMessage = message || '';
    setText(modalStatus, auxiliary === 'Shop' ? localMessage : localMessage || (snapshot && (snapshot.notice || snapshot.message)));
    setText(shellStatus, localMessage || (snapshot && (snapshot.notice || snapshot.message)));
  }
  function invoke(token, view, name, a, b, c) {
    // Java rechecks the exact controller, session owner, token and modal lease.
    if (!ownsBridge(bridge) || !snapshot) return;
    if (privateSession() && (['launch', 'random', 'replay'].indexOf(name) >= 0 ||
        (name === 'load-session' && !sessionPersistence()))) {
      status('New boards, replay and persistence are unavailable in this private qualification session.'); return;
    }
    var owner = bridge;
    var message = owner.action(token, view || 0, name, a || '', b || '', c || '');
    if (!ownsBridge(owner)) return; // End may synchronously tear this UI down.
    if (name === 'acquire' && message && message.indexOf('Added to the real Parts Tray.') === 0)
      message = 'Added to Parts Tray. Click the loose part in the tray and choose Install as, or drag it onto an empty compatible footprint.';
    status(message); schedule();
  }
  function actionButton(parent, text, name, a, b, c) {
    var token = snapshot.token, view = lease;
    return button(parent, text, function () { invoke(token, view, name, a, b, c); });
  }
  function randomSeed() {
    var bytes = new Uint8Array(8), i, j, carry;
    if (window.crypto && window.crypto.getRandomValues) window.crypto.getRandomValues(bytes);
    else for (i = 0; i < 8; i++) bytes[i] = Math.floor(Math.random() * 256);
    var negative = (bytes[0] & 128) !== 0;
    if (negative) {
      carry = 1;
      for (i = 7; i >= 0; i--) {
        carry += 255 - bytes[i]; bytes[i] = carry & 255; carry >>>= 8;
      }
    }
    // Exact base-256 to decimal conversion, never a 64-bit Number or BigInt dependency.
    var decimal = '0';
    for (i = 0; i < 8; i++) {
      carry = bytes[i]; var digits = decimal.split('');
      for (j = digits.length - 1; j >= 0; j--) {
        carry += Number(digits[j]) * 256;
        digits[j] = String(carry % 10); carry = Math.floor(carry / 10);
      }
      decimal = (carry ? String(carry) : '') + digits.join('');
    }
    return (negative ? '-' : '') + decimal;
  }
  function problemReport(parent) {
    var source = { token: snapshot.token, replay: snapshot.replay, epoch: snapshot.epoch,
      build: snapshot.build, screen: snapshot.screen };
    var details = append(parent, 'details', undefined, 'tsj-product-report');
    append(details, 'summary', 'Report a problem');
    append(details, 'p', 'The report includes the pristine replay, build information and what you type below. Nothing is sent automatically.');
    var problem = field(details, 'What happened?', 'textarea');
    problem.rows = 3; problem.maxLength = 2000;
    var expected = field(details, 'What did you expect?', 'textarea');
    expected.rows = 3; expected.maxLength = 2000;
    var steps = field(details, 'Steps to reproduce', 'textarea');
    steps.rows = 5; steps.maxLength = 4000;
    append(details, 'p', 'Include your measurements and repair actions. The replay starts from the original board; it does not include repairs or tray contents.', 'tsj-product-hint');
    var output = readOnly(details, 'Report to copy', ' '); output.rows = 14;
    var notice = append(details, 'p', '', 'tsj-product-hint');
    notice.setAttribute('role', 'status'); notice.setAttribute('aria-live', 'polite');
    function current() {
      return snapshot && !privateSession() && snapshot.token === source.token &&
        snapshot.replay === source.replay && snapshot.epoch === source.epoch &&
        snapshot.build === source.build && snapshot.screen === source.screen;
    }
    function publicText(value, limit, fallback) {
      return typeof value === 'string' && value ? value.slice(0, limit) : fallback;
    }
    function entered(input) { return input.value.slice(0, input.maxLength).trim() || '(not provided)'; }
    function update() {
      if (!current()) return;
      // Only these public identity fields and player-written text enter a report.
      // Never serialize the snapshot, session history, circuit, URL or private proof.
      output.value = [
        'TroubleshootJS problem report (v1)',
        'Replay: ' + publicText(source.replay, 1024, 'No board selected.'),
        'Interpretation: ' + publicText(source.epoch, 128, 'Not available.'),
        'Build: ' + publicText(source.build, 128, 'Not available.'),
        'Reported from: ' + publicText(source.screen, 32, 'Not available.'),
        '', 'What happened:', entered(problem), '', 'Expected behavior:', entered(expected),
        '', 'Steps to reproduce:', entered(steps)
      ].join('\n');
      setText(notice, '');
    }
    [problem, expected, steps].forEach(function (input) { listen(input, 'input', update); });
    button(details, 'Select report', function () {
      if (!current()) return;
      update(); output.focus(); output.select();
      setText(notice, 'Report selected. Use Copy to copy the selected text.');
    });
    update();
  }
  function identity(parent) {
    if (privateSession()) {
      append(parent, 'p', sessionPersistence() ? 'Private qualification session. Normal catalog, HARD and replay remain unavailable.' : 'Private qualification session. Normal catalog, HARD, replay and session files remain unavailable.', 'tsj-product-hint');
      readOnly(parent, 'Interpretation / build', snapshot.epoch + ' / ' + snapshot.build); return;
    }
    var details = append(parent, 'details', undefined, 'tsj-product-identity');
    if (snapshot.imported === true) {
      append(details, 'summary', 'About this imported board');
      append(details, 'p', 'This board comes from your own circuit. To let someone else repair it, save a challenge file. The file holds your circuit text and what you said it should do, so whoever has it can read your circuit. It does not say which part failed.');
      var view = lease, token = snapshot.token;
      var share = button(details, 'Save challenge file', function () { saveChallenge(token, view, share); });
      readOnly(details, 'Interpretation / build', snapshot.epoch + ' / ' + snapshot.build);
      problemReport(details);
      return;
    }
    append(details, 'summary', 'Share pristine challenge');
    append(details, 'p', 'Share this replay code to reconstruct the initial challenge. Repairs and tray contents are not included. Only the current replay format is supported.');
    readOnly(details, 'Pristine challenge replay', snapshot.replay);
    readOnly(details, 'Interpretation / build', snapshot.epoch + ' / ' + snapshot.build);
    append(details, 'p', 'You can select and copy this information for a bug report. Nothing is sent automatically.');
    problemReport(details);
  }
  function importForm(parent, token) {
    var details = append(parent, 'details', undefined, 'tsj-product-replay-disclosure tsj-product-import');
    details.open = importDraft.open;
    listen(details, 'toggle', function () { importDraft.open = details.open; });
    append(details, 'summary', 'Import a circuit');
    var form = append(details, 'div', undefined, 'tsj-product-form');
    append(form, 'h3', 'Turn your circuit into a repair job');
    append(form, 'p', 'Takes a CircuitJS circuit made of one or two DC sources, resistors, default LEDs, silicon diodes, NPN transistors, capacitors, one single-pole relay (125 or 720 ohm coil, with a diode across it), up to two NAND gates or two comparators, up to two switches or push buttons and wires. A chip is powered from your source. Boards of up to 12 parts have been tested. In CircuitJS choose File, then Export As Text, and paste it here.', 'tsj-product-hint');
    var text = field(form, 'Circuit text', 'textarea');
    text.rows = 8; text.spellcheck = false; text.value = importDraft.text;
    var actions = append(form, 'div', undefined, 'tsj-product-actions');
    var report = append(form, 'div', undefined, 'tsj-product-import-report');
    function changed(value) {
      importDraft.text = value; importDraft.loads = []; importDraft.expect = {};
      report.replaceChildren();
    }
    listen(text, 'input', function () { changed(text.value); });
    button(actions, 'Use an example', function () { text.value = sampleCircuit; changed(sampleCircuit); check(); });
    button(actions, 'Check circuit', function () { check(); });

    function ask(expect, seed) {
      var owner = bridge;
      if (!ownsBridge(owner) || !snapshot || snapshot.token !== token) return null;
      return owner.importCircuit(token, importDraft.text, importDraft.loads.join(','), expect, seed);
    }
    function check() {
      var result = ask('', '');
      if (result) show(result);
    }
    function show(result) {
      report.replaceChildren();
      if (result.elements) {
        var table = append(report, 'table', undefined, 'tsj-product-import-table');
        var head = append(append(table, 'thead'), 'tr');
        ['Line', 'Item', 'Used as', 'Note'].forEach(function (title) { append(head, 'th', title); });
        var body = append(table, 'tbody');
        result.elements.forEach(function (item) {
          var row = append(body, 'tr');
          append(row, 'td', String(item.line));
          append(row, 'td', (item.id ? item.id + ' ' : '') + item.name + (item.value ? ', ' + item.value : ''));
          append(row, 'td', item.treatment);
          var note = append(row, 'td', item.problem || item.note || '');
          if (item.resistor) {
            var label = append(note, 'label');
            var box = append(label, 'input'); box.type = 'checkbox';
            box.checked = importDraft.loads.indexOf(item.id) >= 0;
            label.appendChild(document.createTextNode(' ' + item.id + ' is a load outside the board'));
            listen(box, 'change', function () {
              importDraft.loads = importDraft.loads.filter(function (id) { return id !== item.id; });
              if (box.checked) importDraft.loads.push(item.id);
              importDraft.expect = {}; check();
            });
          }
        });
      }
      if (result.error) {
        var error = append(report, 'p', result.error, 'tsj-product-import-error');
        error.setAttribute('role', 'alert');
      }
      if (!result.states) return;
      append(report, 'h4', 'What should it do?');
      append(report, 'p', result.timed ?
        'Say what each output does after power-on. The game checks your circuit against this and never guesses it.' :
        'Tick what is on. The game checks your circuit against this and never guesses it.', 'tsj-product-hint');
      var choices = result.states.map(function (state) {
        var group = append(report, 'fieldset');
        append(group, 'legend', state);
        return result.outputs.map(function (output) {
          var label = append(group, 'label');
          var key = state + '|' + output;
          if (result.timed) {
            label.appendChild(document.createTextNode(output + ' '));
            var select = append(label, 'select');
            importBehaviors.forEach(function (behavior) {
              var option = append(select, 'option', behavior[1]); option.value = behavior[0];
            });
            select.value = importDraft.expect[key] || '0';
            listen(select, 'change', function () { importDraft.expect[key] = select.value; });
            return function () { return select.value; };
          }
          var box = append(label, 'input'); box.type = 'checkbox';
          box.checked = importDraft.expect[key] === '1';
          label.appendChild(document.createTextNode(' ' + output + ' is on'));
          listen(box, 'change', function () { importDraft.expect[key] = box.checked ? '1' : '0'; });
          return function () { return box.checked ? '1' : '0'; };
        });
      });
      button(report, 'Build board', function () {
        var expect = choices.map(function (group) {
          return group.map(function (choice) { return choice(); }).join('');
        }).join('/');
        var built = ask(expect, randomSeed());
        if (!built) return;
        if (built.ok !== true) show(built);
        else { importDraft.open = false; status(''); schedule(); }
      }, 'tsj-product-button tsj-product-primary');
    }
    if (importDraft.open && importDraft.text) check();
  }
  function support(parent) {
    var note = append(parent, 'section', undefined, 'tsj-product-support');
    append(note, 'h3', 'About this desktop alpha');
    if (privateSession()) {
      append(note, 'p', 'This retained private board uses the ordinary ticket, workbench, Shop and customer retest. Normal catalog admission, HARD, new generation and replay remain unavailable.' + (sessionPersistence() ? ' Private session files require this exact qualification board.' : ' Session files remain unavailable.')); return;
    }
    append(note, 'p', 'Thirty-five circuits, from a 3-part indicator to an AC-powered control board with more than 50 parts. Difficulty sets how many parts a board has and which circuits can appear.');
    append(note, 'p', 'Every board is checked before play. PSYCHOTIC is not available yet. These boards are simulations for learning, not a guide to working on real mains equipment. Use Main menu to save or load a session file. Loading restarts dynamic state; retest the board afterward. An update may stop older session files and replay codes from working.');
    append(note, 'p', 'TroubleshootJS is free software under the GNU General Public License, version 2 or later, with no warranty. It is built on CircuitJS1 by Paul Falstad and Iain Sharp.');
  }

  function releaseSessionDownload() {
    if (!sessionDownload) return;
    window.clearTimeout(sessionDownload.timer);
    window.URL.revokeObjectURL(sessionDownload.url);
    sessionDownload = null;
  }
  function detachSessionReader(read) {
    read.reader.onload = read.reader.onerror = read.reader.onabort = null;
  }
  function cancelSessionTransport() {
    if (sessionRead) {
      var read = sessionRead; sessionRead = null;
      detachSessionReader(read);
      if (read.reader.readyState === 1) read.reader.abort();
    }
    releaseSessionDownload();
  }
  function ownsSessionControl(token, view, node) {
    return ownsBridge(bridge) && snapshot && snapshot.token === token && lease === view && node.isConnected &&
      snapshot.screen !== 'PREPARING' && snapshot.screen !== 'RETEST';
  }
  function updateSessionControls() {
    var panel = controls.sessionPanel;
    if (!panel || !panel.isConnected) return;
    if (!sessionPersistence()) { updateSessionHistory(); return; }
    var busy = sessionSaving || sessionRead !== null || snapshot.screen === 'PREPARING' || snapshot.screen === 'RETEST';
    panel.setAttribute('aria-busy', busy ? 'true' : 'false');
    controls.sessionSave.disabled = busy || snapshot.sessionSaveAvailable !== true;
    controls.sessionLoad.disabled = busy;
    controls.sessionPicker.disabled = busy;
    controls.sessionSaveHint.hidden = !snapshot.hasBoard || snapshot.sessionSaveAvailable === true;
    setText(controls.sessionSaveHint, 'Save session becomes available when the current board is ready.');
    updateSessionHistory();
  }
  function ownsHistoryView(history) {
    return history === sessionHistoryView && history.details.open &&
      ownsSessionControl(history.token, history.view, history.details);
  }
  function showSessionHistory(history, offset) {
    if (!ownsHistoryView(history)) return;
    var result;
    try { result = bridge.historyPage(history.token, history.view, offset); }
    catch (error) { result = null; }
    if (!ownsHistoryView(history)) return;
    if (!result || result.ok !== true) {
      history.page = null; history.list.replaceChildren(); history.list.hidden = true;
      history.older.disabled = history.newer.disabled = true;
      setText(history.range, result && result.error || 'Session history is unavailable. Close and reopen it to try again.');
      return;
    }
    history.page = result;
    history.list.replaceChildren(); history.list.start = result.offset + 1;
    result.entries.forEach(function (label) { append(history.list, 'li', label); });
    history.list.hidden = result.entries.length === 0;
    history.list.scrollTop = 0;
    history.older.disabled = result.previousOffset < 0;
    history.newer.disabled = result.nextOffset < 0;
    setText(history.range, result.total ? 'Operations ' + (result.offset + 1) + '–' +
      (result.offset + result.entries.length) + ' of ' + result.total + '.' : 'No session operations yet.');
  }
  function updateSessionHistory() {
    var history = sessionHistoryView;
    if (!history || !ownsHistoryView(history)) return;
    if (history.page && history.page.total === snapshot.sessionHistoryCount) return;
    // Follow new entries only when already viewing the latest page.
    showSessionHistory(history, history.page && history.page.nextOffset >= 0 ? history.page.offset : -1);
  }
  function saveSession(token, view, node) {
    if (!sessionPersistence() || !ownsSessionControl(token, view, node) || sessionRead || sessionSaving) return;
    sessionSaving = true; updateSessionControls(); status('Preparing session download...');
    var link = null;
    try {
      var result = bridge.saveSession(token, view);
      if (!result || result.ok !== true || typeof result.contents !== 'string') {
        status(result && result.error || 'The session could not be saved. Wait for the board to settle and try again.');
        return;
      }
      if (!ownsSessionControl(token, view, node)) return;
      var file = new window.Blob([result.contents], { type: 'text/plain;charset=utf-8' });
      if (!file.size || file.size > sessionFileLimit) {
        status('The session file must be between 1 byte and 2 MiB. It was not downloaded.'); return;
      }
      releaseSessionDownload();
      var download = { url: window.URL.createObjectURL(file), timer: null };
      sessionDownload = download;
      link = append(content, 'a'); link.hidden = true;
      link.href = download.url; link.download = 'troubleshootjs-session.tsjsave'; link.click();
      download.timer = window.setTimeout(function () {
        if (sessionDownload === download) releaseSessionDownload();
      }, 1000);
      status('Session download started. Keep the .tsjsave file to load it later.');
    } catch (error) {
      releaseSessionDownload();
      status('The session download could not start. Check that this browser permits file downloads and try again.');
    } finally {
      if (link) link.remove();
      sessionSaving = false; updateSessionControls();
    }
  }
  function saveChallenge(token, view, node) {
    if (!ownsSessionControl(token, view, node)) return;
    var result;
    try { result = bridge.saveChallenge(token, view); }
    catch (error) { result = null; }
    if (!result || result.ok !== true || typeof result.contents !== 'string') {
      status(result && result.error || 'The challenge file could not be saved. Wait for the board to settle and try again.');
      return;
    }
    downloadFile(result.contents, 'troubleshootjs-challenge.tsjcircuit',
      'Challenge download started. It opens with Load session.');
  }
  function downloadFile(contents, name, done) {
    var link = null;
    try {
      var file = new window.Blob([contents], { type: 'text/plain;charset=utf-8' });
      if (!file.size || file.size > sessionFileLimit) {
        status('The file must be between 1 byte and 2 MiB. It was not downloaded.'); return;
      }
      releaseSessionDownload();
      var download = { url: window.URL.createObjectURL(file), timer: null };
      sessionDownload = download;
      link = append(content, 'a'); link.hidden = true;
      link.href = download.url; link.download = name; link.click();
      download.timer = window.setTimeout(function () {
        if (sessionDownload === download) releaseSessionDownload();
      }, 1000);
      status(done);
    } catch (error) {
      releaseSessionDownload();
      status('The download could not start. Check that this browser permits file downloads and try again.');
    } finally { if (link) link.remove(); }
  }
  function finishSessionRead(read) {
    if (sessionRead !== read || !ownsBridge(read.owner)) { detachSessionReader(read); return false; }
    var current = ownsSessionControl(read.token, read.view, read.picker);
    if (sessionRead === read) sessionRead = null;
    detachSessionReader(read); updateSessionControls(); return current;
  }
  function loadSessionFile(token, view, picker) {
    if (!sessionPersistence() || !ownsSessionControl(token, view, picker) || sessionRead || sessionSaving) return;
    var file = picker.files && picker.files[0]; picker.value = '';
    if (!file) return;
    if (!/\.(tsjsave|tsjcircuit)$/i.test(file.name)) { status('Choose a .tsjsave session file or a .tsjcircuit challenge file.'); return; }
    if (!file.size || file.size > sessionFileLimit) {
      status('Choose a session file between 1 byte and 2 MiB. The current board has not changed.'); return;
    }
    // A finished job has nothing left to lose; an unfinished board does.
    if (snapshot.hasBoard === true && snapshot.completed !== true &&
        !window.confirm('Loading this session replaces the current board. Unsaved repairs on it are lost. Load it?')) {
      status('Nothing was loaded. The current board is unchanged.'); return;
    }
    var read;
    try {
      read = { reader: new window.FileReader(), owner: bridge, token: token, view: view, picker: picker };
      sessionRead = read; updateSessionControls(); status('Reading session file...');
      read.reader.onload = function () {
        var contents = read.reader.result;
        if (!finishSessionRead(read)) return;
        if (typeof contents !== 'string' || !contents.length) {
          status('The session file could not be read as text. The current board has not changed.'); return;
        }
        try { invoke(token, view, 'load-session', contents); }
        catch (error) { status('The session could not be loaded. Return to Main menu and try again.'); }
      };
      read.reader.onerror = function () {
        if (finishSessionRead(read)) status('The session file could not be read. Choose it again or select another file.');
      };
      read.reader.onabort = function () {
        if (finishSessionRead(read)) status('Session file reading was cancelled.');
      };
      read.reader.readAsText(file, 'UTF-8');
    } catch (error) {
      if (read) finishSessionRead(read);
      status('The session file could not be read. Choose it again or select another file.');
    }
  }
  function sessionControls(parent) {
    var panel = append(parent, 'section', undefined, 'tsj-product-form tsj-product-session');
    controls.sessionPanel = panel;
    append(panel, 'h3', 'Your session');
    var token = snapshot.token, view = lease;
    if (sessionPersistence()) {
      if (privateSession()) append(panel, 'p', 'These private session files can be loaded only in this qualification view. Public advanced sessions and replay remain unavailable.', 'tsj-product-hint');
      append(panel, 'p', 'Download a .tsjsave file to keep this board and its parts. Load a current compatible file, or a .tsjcircuit challenge file, from your device (up to 2 MiB). A saved imported board includes its circuit text.', 'tsj-product-hint');
      var disclosure = append(panel, 'p', 'Restoring a session restarts capacitor charge, relay motion, sensor hysteresis, latched logic, controller programs, the timing of intermittent faults and simulation time. Repairs, parts, permanent damage and supply/input settings are preserved. Retest the board after loading.');
      disclosure.id = 'tsj-session-disclosure-' + (++serial);
      var actions = append(panel, 'div', undefined, 'tsj-product-actions');
      var save = controls.sessionSave = button(actions, 'Save session', function () { saveSession(token, view, save); });
      save.hidden = !snapshot.hasBoard; save.disabled = snapshot.sessionSaveAvailable !== true;
      save.setAttribute('aria-describedby', disclosure.id);
      var picker = controls.sessionPicker = append(panel, 'input');
      picker.type = 'file'; picker.accept = '.tsjsave,.tsjcircuit'; picker.hidden = true;
      picker.setAttribute('aria-label', 'Load session file');
      listen(picker, 'change', function () { loadSessionFile(token, view, picker); });
      var load = controls.sessionLoad = button(actions, 'Load session', function () {
        if (!ownsSessionControl(token, view, load)) return;
        try { picker.value = ''; picker.click(); }
        catch (error) { status('The file picker could not open. Try loading the session in a browser with local file support.'); }
      });
      load.setAttribute('aria-describedby', disclosure.id);
      controls.sessionSaveHint = append(panel, 'p', 'Save session becomes available when the current board is ready.', 'tsj-product-hint');
    } else append(panel, 'p', 'Save and load are unavailable for this private qualification session.', 'tsj-product-hint');
    var details = append(panel, 'details'); details.hidden = !snapshot.hasBoard;
    append(details, 'summary', 'Session history');
    var history = sessionHistoryView = { token: token, view: view, details: details, page: null };
    history.range = append(details, 'p', '', 'tsj-product-hint');
    history.range.setAttribute('role', 'status'); history.range.setAttribute('aria-live', 'polite');
    history.list = append(details, 'ol', undefined, 'tsj-session-history');
    history.list.id = 'tsj-session-history-' + (++serial);
    history.list.setAttribute('aria-label', 'Session history'); history.list.tabIndex = 0;
    var navigation = append(details, 'nav', undefined, 'tsj-product-actions');
    navigation.setAttribute('aria-label', 'Session history pages');
    history.older = button(navigation, 'Older operations', function () {
      if (history.page && history.page.previousOffset >= 0) showSessionHistory(history, history.page.previousOffset);
    });
    history.newer = button(navigation, 'Newer operations', function () {
      if (history.page && history.page.nextOffset >= 0) showSessionHistory(history, history.page.nextOffset);
    });
    history.older.setAttribute('aria-controls', history.list.id);
    history.newer.setAttribute('aria-controls', history.list.id);
    history.older.disabled = history.newer.disabled = true;
    listen(details, 'toggle', function () {
      if (history === sessionHistoryView) updateSessionHistory();
    });
    return panel;
  }

  function invalidateView() {
    sessionHistoryView = null;
    cancelSessionTransport();
    if (lease !== null && bridge) bridge.closeView(lease);
    lease = null;
  }
  function inertBackground() {
    Array.prototype.forEach.call(document.body.children, function (node) {
      if (node === overlay || background.some(function (saved) { return saved.node === node; })) return;
      background.push({ node: node, inert: node.getAttribute('inert'), aria: node.getAttribute('aria-hidden') });
      node.setAttribute('inert', ''); node.setAttribute('aria-hidden', 'true');
    });
  }
  function restoreBackground() {
    if (backgroundObserver) backgroundObserver.disconnect();
    background.forEach(function (saved) {
      if (saved.inert === null) saved.node.removeAttribute('inert');
      else saved.node.setAttribute('inert', saved.inert);
      if (saved.aria === null) saved.node.removeAttribute('aria-hidden');
      else saved.node.setAttribute('aria-hidden', saved.aria);
    });
    background = [];
  }
  function focusable() {
    return Array.prototype.filter.call(dialog.querySelectorAll('button, input, select, textarea, a[href], summary, [tabindex]'), function (node) {
      // Chromium can report rectangles for fields inside a closed disclosure.
      if (node.disabled || node.tabIndex < 0 || !node.getClientRects().length || node.closest('[inert]')) return false;
      for (var parent = node; parent && parent !== dialog; parent = parent.parentElement) {
        if (parent.tagName === 'DETAILS' && !parent.open &&
            !(node.tagName === 'SUMMARY' && node.parentElement === parent)) return false;
      }
      return true;
    });
  }
  function focusDialog() { (focusable()[0] || dialog).focus(); }
  function showOverlay() {
    closeNativeTools();
    if (!window.tsjWorkbenchOverlayOpen) returnFocus = document.activeElement;
    overlay.classList.add('is-open'); overlay.hidden = false;
    window.tsjWorkbenchOverlayOpen = true;
    // Focus before aria-hiding the previous focused subtree.
    dialog.focus(); inertBackground();
    if (window.MutationObserver) {
      if (!backgroundObserver) {
        var owner = bridge;
        backgroundObserver = new window.MutationObserver(function () { if (ownsBridge(owner)) inertBackground(); });
      }
      backgroundObserver.observe(document.body, { childList: true });
    }
  }
  function hideOverlay() {
    invalidateView(); restoreBackground();
    overlay.classList.remove('is-open'); overlay.hidden = true;
    window.tsjWorkbenchOverlayOpen = false;
    // The bench receives the WORKBENCH snapshot just before this transition.
    // Re-sync after the overlay gate opens so its real instrument controls do
    // not remain disabled from the ticket/preparation screen.
    if (window.tsjBenchInstruments && snapshot) window.tsjBenchInstruments.mount(snapshot);
    if (returnFocus && returnFocus.isConnected && !returnFocus.disabled && !returnFocus.closest('[inert]')) returnFocus.focus();
    else if (controls.menu) controls.menu.focus();
    returnFocus = null;
  }
  function openAuxiliary(name) {
    auxiliaryFocus = document.activeElement;
    if (!auxiliary && snapshot.screen !== 'WORKBENCH') {
      // Keep the actual menu/ticket controls while a reference view is open.
      // This preserves entered text, selections and the exact return-focus node.
      savedContent = Array.prototype.slice.call(content.childNodes);
      savedStart = controls.start;
    }
    auxiliary = name; localMessage = ''; renderedKey = ''; render();
  }
  function closeAuxiliary() {
    if (!auxiliary) return;
    auxiliary = ''; invalidateView(); renderedKey = ''; render();
    if (window.tsjWorkbenchOverlayOpen && auxiliaryFocus && auxiliaryFocus.isConnected && dialog.contains(auxiliaryFocus)) auxiliaryFocus.focus();
    auxiliaryFocus = null;
  }

  function menu(parent) {
    var intro = append(parent, 'header', undefined, 'tsj-product-intro');
    append(intro, 'p', 'THE ELECTRONICS REPAIR GAME', 'tsj-product-eyebrow');
    append(intro, 'h3', 'Troubleshoot!', 'tsj-retro-title');
    append(intro, 'p', 'A customer. A faulty board. A bench full of possibilities.');
    var process = append(intro, 'ol', undefined, 'tsj-product-process');
    ['Examine', 'Measure', 'Isolate', 'Repair', 'Retest'].forEach(function (step) { append(process, 'li', step); });
    sessionControls(parent);
    if (!privateSession()) {
      var setup = append(parent, 'div', undefined, 'tsj-product-setup');
      var form = append(setup, 'form', undefined, 'tsj-product-form tsj-product-new-board');
      append(form, 'h3', 'Start a service job');
      var choices = append(form, 'div', undefined, 'tsj-product-choices');
      var profile = field(choices, 'Difficulty', 'select');
      var draft = menuDraft;
      [['EASY', '3 to 7 parts'], ['MEDIUM', '8 to 16 parts'], ['HARD', '17 to 60 parts'], ['PSYCHOTIC', 'unavailable']].forEach(function (level) {
        var option = append(profile, 'option', level[0] + ' — ' + level[1]);
        option.value = level[0]; option.disabled = level[0] === 'PSYCHOTIC';
      });
      if (draft.profile) profile.value = draft.profile;
      var token = snapshot.token, view = lease;
      button(form, 'Play', function () {
        // Only the difficulty is chosen here. Entropy is not a board seed: the Java launch
        // owner deals the circuit, then selects and publishes the actual seed.
        invoke(token, view, 'random', '', randomSeed(), profile.value);
      }, 'tsj-product-button tsj-product-primary');
      append(form, 'p', 'You get a random circuit on a newly laid-out board. Every board is checked before its ticket appears, and the largest ones take longer to prepare.', 'tsj-product-hint');
      var exact = append(form, 'details', undefined, 'tsj-product-exact');
      exact.open = draft.exactOpen; listen(exact, 'toggle', function () { draft.exactOpen = exact.open; });
      append(exact, 'summary', 'Choose a specific board');
      var family = field(exact, 'Board family', 'select');
      function updateFamilies() {
        var selected = family.value || draft.family;
        family.replaceChildren();
        snapshot.families.forEach(function (item) {
          if (item.profile !== profile.value) return;
          var option = append(family, 'option', item.name); option.value = item.id;
          if (item.id === selected) option.selected = true;
        });
      }
      listen(profile, 'change', function () { updateFamilies(); draft.profile = profile.value; draft.family = family.value; });
      listen(family, 'change', function () { draft.family = family.value; });
      updateFamilies();
      button(exact, 'New board of this family', function () {
        invoke(token, view, 'random', family.value, randomSeed(), profile.value);
      }, 'tsj-product-button');
      var seed = field(exact, 'Exact seed (signed decimal integer)');
      seed.type = 'text'; seed.value = draft.seed; seed.required = true;
      listen(seed, 'input', function () { draft.seed = seed.value; });
      // Room for stray spaces in a paste; a short limit silently drops digits and names another seed.
      seed.maxLength = 40; seed.autocomplete = 'off'; seed.spellcheck = false;
      append(exact, 'p', 'An exact seed can fail preparation. It is never replaced with another seed.', 'tsj-product-hint');
      var launch = append(exact, 'button', 'Prepare exact seed', 'tsj-product-button'); launch.type = 'submit';
      listen(form, 'submit', function (event) {
        event.preventDefault(); invoke(token, view, 'launch', family.value, seed.value.trim(), profile.value);
      });
      importForm(parent, token);
      var replayDetails = append(parent, 'details', undefined, 'tsj-product-replay-disclosure');
      append(replayDetails, 'summary', 'Open a saved replay code');
      var replayForm = append(replayDetails, 'form', undefined, 'tsj-product-form tsj-product-replay');
      append(replayForm, 'h3', 'Return to a challenge');
      append(replayForm, 'p', 'Paste a current replay to reconstruct its initial board. Repairs and tray contents are not saved.', 'tsj-product-hint');
      var replay = field(replayForm, 'Open current replay', 'textarea'); replay.rows = 2; replay.required = true; replay.spellcheck = false;
      var open = append(replayForm, 'button', 'Prepare replay', 'tsj-product-button'); open.type = 'submit';
      listen(replayForm, 'submit', function (event) { event.preventDefault(); invoke(token, view, 'replay', replay.value); });
    }
    if (snapshot.hasBoard) actionButton(parent, 'Resume current board', 'resume');
    var links = append(parent, 'div', undefined, 'tsj-product-actions');
    button(links, 'Resources', function () { openAuxiliary('Resources'); });
    button(links, 'Settings', function () { openAuxiliary('Settings'); });
    var about = append(parent, 'details', undefined, 'tsj-product-about');
    append(about, 'summary', 'About this alpha'); support(about); identity(parent);
  }
  function ticket(parent) {
    var sheet = append(parent, 'article', undefined, 'tsj-product-ticket');
    append(sheet, 'p', snapshot.returnVisit ? 'RETURN VISIT' : 'SERVICE JOB', 'tsj-product-eyebrow');
    append(sheet, 'h3', 'Customer complaint'); append(sheet, 'p', snapshot.complaint, 'tsj-product-complaint');
    var retest = append(sheet, 'section', undefined, 'tsj-product-retest');
    append(retest, 'h3', 'Functional retest'); append(retest, 'p', snapshot.retestInstruction);
    append(parent, 'p', 'Examine the board and use the instruments to identify a repair. Switch off every supply and wait for stored energy to discharge before changing parts.', 'tsj-product-hint');
    var actions = append(parent, 'div', undefined, 'tsj-product-actions');
    controls.start = actionButton(actions, 'Accept ticket and start', 'resume');
    controls.start.classList.add('tsj-product-primary');
    actionButton(actions, 'Main menu', 'menu');
    button(actions, 'Resources', function () { openAuxiliary('Resources'); });
    identity(parent);
  }
  function results(parent) {
    var result = append(parent, 'section', undefined, 'tsj-product-ticket tsj-product-success');
    append(result, 'p', 'FUNCTION VERIFIED', 'tsj-product-eyebrow');
    append(result, 'h3', 'Ready to return to the customer.');
    append(result, 'p', 'The live board passed the customer’s functional checks.');
    append(result, 'p', 'You can keep using this board. Later changes do not alter the recorded retest result.');
    append(result, 'p', snapshot.message);
    if (snapshot.review) {
      var review = append(result, 'details', undefined, 'tsj-product-about');
      append(review, 'summary', 'Job review (optional)');
      append(review, 'p', 'Score ' + snapshot.review.score + ' of 100');
      var deductions = append(review, 'ul');
      snapshot.review.lines.forEach(function (line) { append(deductions, 'li', line); });
      append(review, 'p', 'Measuring, lifting leads, copper repairs, retests and time cost nothing.',
        'tsj-product-hint');
    }
    var actions = append(parent, 'div', undefined, 'tsj-product-actions');
    if (privateSession()) actionButton(actions, 'Close session', 'end-qualification').classList.add('tsj-product-primary');
    else {
      if (!snapshot.heldInService) actionButton(actions, 'Hand it back to the customer', 'handback')
        .classList.add('tsj-product-primary');
      var again = actionButton(actions, 'New board / Main menu', 'menu');
      if (snapshot.heldInService) again.classList.add('tsj-product-primary');
      if (snapshot.imported !== true) actionButton(actions, 'Replay this challenge', 'replay', snapshot.replay);
    }
    actionButton(actions, 'Return to board', 'resume'); identity(parent);
  }
  function shop(parent) {
    var storefront = append(parent, 'div', undefined, 'tsj-store');
    var toolbar = append(storefront, 'div', undefined, 'tsj-store-toolbar');
    append(toolbar, 'span', 'Local shop', 'tsj-store-local');
    append(toolbar, 'div', 'store.copperline.example/components', 'tsj-store-address');
    var supplier = append(storefront, 'header', undefined, 'tsj-store-supplier');
    var brand = append(supplier, 'div');
    append(brand, 'p', 'ELECTRONIC COMPONENTS', 'tsj-store-eyebrow');
    append(brand, 'h3', 'Copperline Supply Co.');
    controls.shopTrayCount = append(supplier, 'p', undefined, 'tsj-store-tray');
    var intro = append(storefront, 'section', undefined, 'tsj-store-intro');
    append(intro, 'h3', 'The right part starts with the specification.');
    append(intro, 'p', 'Browse by rating and lead spacing. Add a part to your Parts Tray, click the loose part in the tray and choose Install as, or drag it onto an empty compatible footprint.');
    var browse = append(storefront, 'div', undefined, 'tsj-store-browse');
    controls.shopNav = append(browse, 'nav', undefined, 'tsj-store-categories');
    controls.shopNav.setAttribute('aria-label', 'Component categories');
    var searchRow = append(browse, 'div', undefined, 'tsj-store-search');
    controls.shopSearch = field(searchRow, 'Search components');
    controls.shopSearch.type = 'search'; controls.shopSearch.placeholder = 'Value or specification, e.g. 330, 1k, 10k or 1M';
    controls.shopSearch.autocomplete = 'off';
    listen(controls.shopSearch, 'input', filterShop);
    button(searchRow, 'Clear search', function () {
      controls.shopSearch.value = ''; filterShop(); controls.shopSearch.focus();
    });
    controls.shopNote = append(storefront, 'p', undefined, 'tsj-product-notice tsj-store-note');
    controls.shopResults = append(storefront, 'p', undefined, 'tsj-store-results');
    controls.shopResults.setAttribute('role', 'status');
    controls.shopList = append(storefront, 'div', undefined, 'tsj-store-grid');
    controls.shopEmpty = append(storefront, 'p', 'No components match. Try another search or choose All parts.', 'tsj-store-empty');
    shopSignature = ''; shopRows = []; shopCategories = []; shopCategory = ''; updateShop();
  }
  function compactShopText(value) { return value.toLowerCase().replace(/\s+/g, ''); }
  function metricShopValue(value) {
    var match = /^(\d+(?:\.\d+)?)([kKmM])$/.exec(value);
    if (!match) return null;
    var multiplier = match[2] === 'k' || match[2] === 'K' ? 1000 : match[2] === 'M' ? 1000000 : 0.001;
    var expanded = Number(match[1]) * multiplier;
    return isFinite(expanded) ? String(expanded) : null;
  }
  function containsWholeShopNumber(text, number) {
    var index = text.indexOf(number);
    while (index >= 0) {
      var before = index === 0 ? '' : text.charAt(index - 1);
      var after = text.charAt(index + number.length);
      if (!/[0-9.]/.test(before) && !/[0-9.]/.test(after)) return true;
      index = text.indexOf(number, index + 1);
    }
    return false;
  }
  function filterShop() {
    // Filtering only changes presentation; every recipe comes from the live catalog.
    var terms = controls.shopSearch.value.trim().split(/\s+/);
    var words = terms.map(function (term) { return term.toLowerCase(); });
    var shown = 0;
    shopRows.forEach(function (row) {
      row.card.hidden = !!((shopCategory && row.type !== shopCategory) || words.some(function (word, index) {
        // A number names a whole value: 330 must not also list 3300 or 33000.
        var number = metricShopValue(terms[index]) || (/^\d+(\.\d+)?$/.test(word) ? word : null);
        if (number) return !containsWholeShopNumber(row.search, number) &&
          !containsWholeShopNumber(row.compactSearch, compactShopText(word));
        return row.search.indexOf(word) < 0 && row.compactSearch.indexOf(compactShopText(word)) < 0;
      }));
      if (!row.card.hidden) shown++;
    });
    shopCategories.forEach(function (category) {
      category.button.setAttribute('aria-pressed', String(category.id === shopCategory));
    });
    setText(controls.shopResults, 'Showing ' + shown + ' of ' + shopRows.length + ' components');
    controls.shopEmpty.hidden = shown !== 0 || shopRows.length === 0;
  }
  function componentIllustration(parent, type) {
    // Decorative type silhouettes, not package drawings or electrical nameplates.
    // In particular the resistor has no value bands and LEDs have no color claim.
    var shapes = {
      RESISTOR: ['M10 32H36 M84 32H110', 'M41 22H79Q84 22 84 27V37Q84 42 79 42H41Q36 42 36 37V27Q36 22 41 22Z'],
      CAPACITOR: ['M49 44V59 M71 44V59', 'M40 16Q40 9 60 9Q80 9 80 16V41Q80 48 60 48Q40 48 40 41Z', 'M40 16Q60 24 80 16'],
      DIODE: ['M10 32H39 M81 32H110', 'M43 23H77Q81 23 81 27V37Q81 41 77 41H43Q39 41 39 37V27Q39 23 43 23Z', 'M72 24V40'],
      LED: ['M53 45V59 M67 45V56', 'M44 41V28A16 16 0 0 1 76 28V41Z', 'M40 43H80 M51 27Q51 20 58 19'],
      NPN_TRANSISTOR: ['M49 39V58 M60 39V58 M71 39V58', 'M40 20Q60 3 80 20V39H40Z'],
      NMOS_TRANSISTOR: ['M49 43V59 M60 43V59 M71 43V59', 'M50 24V9H70V24 M43 24H77V44H43Z', 'M63 16A3 3 0 1 1 57 16A3 3 0 1 1 63 16'],
      SUPERVISOR: ['M46 44V58 M60 44V58 M74 44V58', 'M40 44V22Q60 8 80 22V44Z', 'M46 28H74'],
      REFERENCE: ['M46 44V58 M60 44V58 M74 44V58', 'M40 44V22Q60 8 80 22V44Z', 'M52 34H68 M60 26V42'],
      SWITCH: ['M44 46V56 M56 46V56 M68 46V56 M80 46V56 M44 8V18 M56 8V18 M68 8V18 M80 8V18', 'M36 18H88V46H36Z', 'M50 36L72 28'],
      MOTOR_DRIVER: ['M44 46V56 M56 46V56 M68 46V56 M80 46V56 M44 8V18 M56 8V18 M68 8V18 M80 8V18', 'M36 18H88V46H36Z', 'M52 39V25L62 33L72 25V39'],
      LATCH: ['M44 46V56 M56 46V56 M68 46V56 M80 46V56 M44 8V18 M56 8V18 M68 8V18 M80 8V18', 'M36 18H88V46H36Z', 'M58 26H50V32H58V38H50 M66 26V38H74'],
      FLIPFLOP: ['M44 46V56 M56 46V56 M68 46V56 M80 46V56 M44 8V18 M56 8V18 M68 8V18 M80 8V18', 'M36 18H88V46H36Z', 'M36 27L44 32L36 37'],
      SHIFT_REGISTER: ['M38 46V56 M50 46V56 M62 46V56 M74 46V56 M86 46V56 M38 8V18 M50 8V18 M62 8V18 M74 8V18 M86 8V18', 'M30 18H94V46H30Z', 'M42 32H82 M74 26L82 32L74 38'],
      DRIVER: ['M38 46V56 M50 46V56 M62 46V56 M74 46V56 M86 46V56 M38 8V18 M50 8V18 M62 8V18 M74 8V18 M86 8V18', 'M30 18H94V46H30Z', 'M37 39A2 2 0 1 1 41 39A2 2 0 1 1 37 39'],
      DISPLAY: ['M48 52V60 M60 52V60 M72 52V60 M48 4V12 M60 4V12 M72 4V12', 'M38 12H82V52H38Z', 'M52 19H68 M70 21V30 M70 34V43 M52 45H68 M50 34V43 M50 21V30 M52 32H68'],
      RELAY: ['M38 46V57 M49 46V57 M60 46V57 M71 46V57 M82 46V57', 'M31 14H89V46H31Z', 'M42 31H46C46 18 56 18 56 31C56 18 66 18 66 31C66 18 76 18 76 31H80']
    };
    if (!shapes[type]) return;
    var svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
    svg.setAttribute('viewBox', '0 0 120 64'); svg.setAttribute('class', 'tsj-store-component'); svg.setAttribute('data-part', type);
    svg.setAttribute('aria-hidden', 'true'); svg.setAttribute('focusable', 'false');
    shapes[type].forEach(function (shape, index) {
      var path = document.createElementNS('http://www.w3.org/2000/svg', 'path');
      path.setAttribute('d', shape); path.setAttribute('class', index === 1 ? 'tsj-store-component-body' : 'tsj-store-component-line');
      svg.appendChild(path);
    });
    parent.appendChild(svg);
  }
  function updateShop() {
    if (!controls.shopList) return;
    var catalogs = snapshot.catalogs || [];
    var signature = JSON.stringify(catalogs.map(function (catalog) {
      return [catalog.id, catalog.title, catalog.entries];
    }));
    if (signature !== shopSignature) {
      // Ephemeral recipe handles must not survive a changed catalog interpretation.
      if (shopSignature) { invalidateView(); lease = bridge.openView(); }
      shopSignature = signature; shopRows = []; shopCategories = [];
      controls.shopList.replaceChildren(); controls.shopNav.replaceChildren();
      if (!catalogs.some(function (catalog) { return catalog.id === shopCategory; })) shopCategory = '';
      function categoryButton(id, title) {
        var node = button(controls.shopNav, title, function () { shopCategory = id; filterShop(); });
        shopCategories.push({ id: id, button: node });
      }
      categoryButton('', 'All parts');
      catalogs.forEach(function (catalog) {
        categoryButton(catalog.id, catalog.title);
        catalog.entries.forEach(function (entry) {
          var card = append(controls.shopList, 'article', undefined, 'tsj-store-card');
          componentIllustration(card, catalog.id);
          append(card, 'p', catalog.title, 'tsj-store-type');
          var title = append(card, 'h4', entry.label);
          title.id = 'tsj-store-spec-' + (++serial); card.setAttribute('aria-labelledby', title.id);
          var token = snapshot.token, view = lease;
          var acquire = button(card, 'Add to Parts Tray', function () {
            invoke(token, view, 'acquire', catalog.id, entry.id);
          }, 'tsj-product-button tsj-store-add');
          acquire.setAttribute('aria-label', 'Add to Parts Tray: ' + catalog.title + ', ' + entry.label);
          var searchText = (catalog.title + ' ' + entry.label).toLowerCase();
          shopRows.push({ type: catalog.id, card: card, acquire: acquire, search: searchText,
            compactSearch: compactShopText(searchText) });
        });
      });
      if (!shopRows.length) append(controls.shopList, 'p', 'This board has no available components.');
      filterShop();
    }
    var available = snapshot.screen === 'WORKBENCH' && snapshot.ready && snapshot.isolated;
    setText(controls.shopNote, available ? 'Supplies isolated. Charged parts may need more time to discharge before they can be added.' :
      'Switch off every board supply and wait for stored energy to discharge before adding parts to your tray.');
    var looseCount = catalogs.reduce(function (total, catalog) { return total + catalog.looseCount; }, 0);
    setText(controls.shopTrayCount, 'Parts Tray · ' + looseCount + ' loose ' + (looseCount === 1 ? 'part' : 'parts'));
    shopRows.forEach(function (row) {
      row.acquire.disabled = !available;
    });
  }

  function resources(parent) {
    var sections = [
      ['Navigate the bench', 'Use Fit bench, Zoom + / −, and the top/bottom copper controls. The mouse wheel zooms; Shift-drag or middle-drag pans. Hold Space over the board for the inspection loupe; release it to return to the permanent view.'],
      ['Place probes', 'Select DCV, AC V~, Ohms, continuity, diode or scope/frequency mode. Left click places the red probe; right click places the black probe. Selecting the active mode again exits it. Use accessible pads, terminals or exposed copper.'],
      ['DC voltage', 'Measure between two electrical endpoints with the required supplies on. The sign is red relative to black. Observe the instrument’s reference-domain and readiness messages.'],
      ['AC voltage (V~)', 'AC RMS is a differential red-minus-black measurement. The red and black probe endpoints define the reference; interpret the result only as that differential measurement. Keep the required supplies on and follow any readiness, range or unsupported-measurement message.'],
      ['Scope and frequency (Hz)', 'The scope has two channels. The black probe is the ground of both: CH1 is the red probe, and CH2 is a blue probe that you place after switching CLICK to CH2. Both channels use one solver-time clock, so their timing can be compared; the shared ground means neither channel is isolated from the other. MATH shows CH1 minus CH2, AC coupling removes the average level, and HOLD freezes the screen until you move a probe or the board changes. An insufficient or aliased display is not a measurement. Treat clipped, unavailable or unsupported views as inconclusive and follow the instrument message.'],
      ['Ohms and continuity', 'Disconnect all board supplies and allow stored energy to discharge. In-circuit readings include parallel paths: a low resistance or continuity tone does not by itself identify a failed part. Isolate a lead or remove a part when needed to distinguish paths.'],
      ['Diode mode', 'Use an isolated, discharged board. The instrument applies a test current; polarity and parallel paths affect the reading. Reverse the probes to compare directions. Follow any settling or unsupported-measurement message.'],
      ['Repair and verify', 'Isolate every supply and wait for discharge. Remove the part to the Parts Tray, acquire an appropriate loose replacement from Shop, click the loose part in the Parts Tray and choose Install as, or drag it onto an empty compatible footprint. Restore the relevant supplies and inputs, then run the customer retest. A part swap alone does not establish that the customer’s problem is fixed.']
    ];
    append(parent, 'p', 'Measurement, navigation and repair references for the workbench.', 'tsj-product-hint');
    var guides = append(parent, 'div', undefined, 'tsj-product-guides');
    sections.forEach(function (section) {
      var guide = append(guides, 'section', undefined, 'tsj-product-guide');
      append(guide, 'h3', section[0]); append(guide, 'p', section[1]);
    });
    append(parent, 'h3', 'Resistor color reference');
    append(parent, 'p', 'Four bands: first two digits × multiplier, then tolerance. Five bands: first three digits × multiplier, then tolerance. Example: brown–black–red–gold = 1 kΩ ±5%. Read from the end opposite the spaced tolerance band.');
    var table = append(parent, 'table', undefined, 'tsj-product-reference');
    append(table, 'caption', 'Resistor bands: digit, multiplier and tolerance');
    var head = append(append(table, 'thead'), 'tr');
    ['Color', 'Digit', 'Multiplier', 'Tolerance'].forEach(function (label) { var th = append(head, 'th', label); th.scope = 'col'; });
    var body = append(table, 'tbody');
    [['Black','0','×1','—'],['Brown','1','×10','±1%'],['Red','2','×100','±2%'],['Orange','3','×1 k','—'],['Yellow','4','×10 k','—'],['Green','5','×100 k','±0.5%'],['Blue','6','×1 M','±0.25%'],['Violet','7','×10 M','±0.1%'],['Gray','8','×100 M','±0.05%'],['White','9','×1 G','—'],['Gold','—','×0.1','±5%'],['Silver','—','×0.01','±10%'],['None','—','—','±20%']].forEach(function (row) {
      var tr = append(body, 'tr'); tr.setAttribute('data-band', row[0].toLowerCase());
      row.forEach(function (value) { append(tr, 'td', value); });
    });
    support(parent); identity(parent);
  }
  function applySettings() {
    document.body.classList.toggle('tsj-high-contrast', settings.highContrast);
    document.body.classList.toggle('tsj-large-text', settings.largeText);
    document.body.classList.toggle('tsj-reduced-motion', settings.reducedMotion);
  }
  function loadSettings() {
    try {
      var raw = window.localStorage.getItem(settingsKey);
      if (raw !== null) {
        var stored = JSON.parse(raw), keys = ['version', 'highContrast', 'largeText', 'reducedMotion'];
        if (!stored || Array.isArray(stored) || Object.keys(stored).length !== keys.length || stored.version !== 1 ||
            keys.slice(1).some(function (key) { return typeof stored[key] !== 'boolean'; })) throw new Error('Invalid presentation format');
        settings = stored;
      }
      settingsNotice = 'Presentation preferences are stored in this browser when you change them.';
    } catch (error) {
      settingsNotice = 'Saved preferences could not be read. Defaults apply for this session; a change will attempt to save them.';
    }
    applySettings();
  }
  function settingsPage(parent) {
    append(parent, 'p', 'Make the workbench comfortable to read. These preferences change interface presentation; board and instrument behavior stays the same.', 'tsj-product-hint');
    var note = append(parent, 'p', settingsNotice, 'tsj-product-notice'); note.setAttribute('role', 'status');
    [['highContrast', 'Higher contrast interface', 'Increase contrast for panels, text and controls.'], ['largeText', 'Larger interface text', 'Increase the size of text in menus and workbench controls.'], ['reducedMotion', 'Reduce interface motion', 'Keep interface transitions and scrolling immediate.']].forEach(function (item) {
      var label = append(parent, 'label', undefined, 'tsj-product-check');
      var input = append(label, 'input'); input.type = 'checkbox'; input.checked = settings[item[0]];
      var description = append(label, 'span');
      var title = append(description, 'strong', item[1]); title.id = 'tsj-preference-title-' + (++serial);
      var hint = append(description, 'small', item[2]); hint.id = 'tsj-preference-hint-' + serial;
      input.setAttribute('aria-labelledby', title.id); input.setAttribute('aria-describedby', hint.id);
      listen(input, 'change', function () {
        settings[item[0]] = input.checked; applySettings();
        try {
          window.localStorage.setItem(settingsKey, JSON.stringify(settings));
          settingsNotice = 'Preferences saved in this browser.';
        } catch (error) { settingsNotice = 'Storage is unavailable. These preferences apply only to this session.'; }
        setText(note, settingsNotice);
      });
    });
    if (window.tsjBenchAudio) {
      var audioLabel = append(parent, 'label', undefined, 'tsj-product-check');
      var audioInput = append(audioLabel, 'input'); audioInput.type = 'checkbox';
      audioInput.checked = !window.tsjBenchAudio.getMuted();
      audioInput.setAttribute('aria-label', 'Relay contact sounds');
      var audioText = append(audioLabel, 'span');
      append(audioText, 'strong', 'Relay contact sounds');
      append(audioText, 'small', 'Mechanical clicks follow actual relay pickup and release.');
      listen(audioInput, 'change', function () { window.tsjBenchAudio.setMuted(!audioInput.checked); });
    }
    append(parent, 'p', privateSession() ? (sessionPersistence() ? 'Use Main menu for private session files and Session history. Public replay remains unavailable; loading restarts dynamic state.' : 'Session history remains available. Save, load and replay are unavailable in this private qualification session.') :
      'Use Main menu to save or load a session file and review Session history. Loading restarts dynamic state; retest the board afterward.');
  }

  function progressView(parent) {
    var panel = append(parent, 'section', undefined, 'tsj-generation-progress');
    append(panel, 'div', 'CIRCUIT CHECK', 'tsj-product-eyebrow');
    controls.progressLabel = append(panel, 'h3', 'Resolve circuit');
    controls.progress = append(panel, 'progress'); controls.progress.max = 100; controls.progress.value = 0;
    controls.progress.setAttribute('aria-label', 'Board preparation: completed verification stages');
    controls.progressCount = append(panel, 'strong', '0%');
    controls.progressDetail = append(panel, 'p', 'Starting the simulation...', 'tsj-progress-detail');
    controls.progressDetail.setAttribute('role', 'status');
    controls.progressSteps = append(panel, 'ol', undefined, 'tsj-progress-stages');
    ['Resolve', 'Build & test', 'PCB', 'Measurements', 'Ticket', 'Ready'].forEach(function (name) {
      append(controls.progressSteps, 'li', name);
    });
  }
  function updateProgress() {
    if (!controls.progress) return;
    var p = snapshot.progress;
    if (!p) {
      controls.progress.removeAttribute('value');
      setText(controls.progressCount, '');
      setText(controls.progressLabel, 'Starting circuit checks');
      setText(controls.progressDetail, 'Waiting for the current build to report its first completed step.');
      return;
    }
    controls.progress.value = p.percent;
    controls.progress.setAttribute('aria-valuetext', p.label + ', stage ' + p.phase + ' of ' + p.phases);
    setText(controls.progressLabel, p.label); setText(controls.progressCount, p.percent + '%');
    if (p.paused) {
      setText(controls.progressLabel, 'Preparation paused');
      setText(controls.progressDetail, 'This tab is in the background. Return here to continue the same checks; no work is discarded.');
      return;
    }
    var age = Math.floor(p.lastUpdateAgeMs / 1000);
    setText(controls.progressDetail, Math.floor(p.elapsedMs / 1000) + 's elapsed / ' + p.units +
      ' work units completed' + (age >= 3 ? ' / Last completed step ' + age + 's ago; working on the next check.' : ''));
    Array.prototype.forEach.call(controls.progressSteps.children, function (node, index) {
      node.classList.toggle('is-done', index + 1 < p.phase);
      node.classList.toggle('is-current', index + 1 === p.phase);
    });
  }

  function closeNativeTools() {
    nativeTools.forEach(function (tool) {
      if (tool.panel.isConnected && typeof tool.panel.hidePopover === 'function' && tool.panel.matches(':popover-open')) tool.panel.hidePopover();
    });
  }
  function releaseNativeTool(tool) {
      if (tool.panel.isConnected && typeof tool.panel.hidePopover === 'function' && tool.panel.matches(':popover-open')) tool.panel.hidePopover();
      removeListeners(tool.trigger); removeListeners(tool.panel); tool.trigger.remove();
      ['id', 'role', 'popover'].forEach(function (name) {
        if (tool.attributes[name] === null) tool.panel.removeAttribute(name);
        else tool.panel.setAttribute(name, tool.attributes[name]);
      });
      tool.panel.classList.toggle('tsj-native-popover', tool.nativePopover);
      ['--tsj-tool-left', '--tsj-tool-top'].forEach(function (name) {
        var value = tool.styles[name];
        if (!value.value) tool.panel.style.removeProperty(name);
        else tool.panel.style.setProperty(name, value.value, value.priority);
      });
  }
  function releaseNativeTools() {
    nativeTools.forEach(releaseNativeTool);
    nativeTools = [];
  }
  function positionNativeTool(tool) {
    var bounds = tool.trigger.getBoundingClientRect();
    // This positions a DOM tool panel only. It never touches the board viewport.
    var width = Math.min(340, Math.max(240, window.innerWidth - 24));
    tool.panel.style.setProperty('--tsj-tool-left', Math.max(12, Math.min(bounds.left, window.innerWidth - width - 12)) + 'px');
    tool.panel.style.setProperty('--tsj-tool-top', Math.min(bounds.bottom + 10, window.innerHeight - 120) + 'px');
  }
  function updateNativeTools() {
    if (!toolbarHost) return;
    nativeTools = nativeTools.filter(function (tool) {
      if (toolbarHost.contains(tool.panel)) return true;
      releaseNativeTool(tool); return false;
    });
    var labels = {
      'Bench power': ['Supplies', 'power'], 'Board view': ['View', 'view'],
      'Service ticket': ['Ticket', 'ticket'], 'Component': ['Component', 'component'],
      'Parts Tray': ['Parts tray', 'parts']
    };
    Array.prototype.forEach.call(toolbarHost.querySelectorAll('.tsj-component-panel'), function (panel) {
      var label = panel.getAttribute('aria-label'), presentation = labels[label];
      if (!presentation) return;
      var tool = nativeTools.filter(function (item) { return item.panel === panel; })[0];
      if (!tool) {
        // Keep each native table in its original GWT cell. The browser top layer
        // displays the same widget; no cloned controls or alternate owner exists.
        var attributes = {}, styles = {};
        ['id', 'role', 'popover'].forEach(function (name) { attributes[name] = panel.getAttribute(name); });
        ['--tsj-tool-left', '--tsj-tool-top'].forEach(function (name) {
          styles[name] = { value: panel.style.getPropertyValue(name), priority: panel.style.getPropertyPriority(name) };
        });
        var nativePopover = panel.classList.contains('tsj-native-popover');
        if (!panel.id) panel.id = 'tsj-native-tool-' + (++serial);
        // Board view holds the probe-terminal controls a player uses between other
        // clicks, so it stays open until its trigger or Escape closes it.
        var persistent = label === 'Board view';
        panel.setAttribute('popover', persistent ? 'manual' : 'auto'); panel.setAttribute('role', 'dialog');
        panel.classList.add('tsj-native-popover');
        var trigger = element('button', presentation[0], 'tsj-product-button tsj-tool-trigger');
        trigger.type = 'button'; trigger.title = label; trigger.setAttribute('aria-label', label);
        trigger.setAttribute('popovertarget', panel.id); trigger.setAttribute('aria-haspopup', 'dialog');
        icon(trigger, presentation[1]); panel.parentNode.insertBefore(trigger, panel);
        tool = { panel: panel, trigger: trigger, attributes: attributes, styles: styles, nativePopover: nativePopover }; nativeTools.push(tool);
        listen(trigger, 'click', function () { positionNativeTool(tool); });
        if (persistent) listen(panel, 'keydown', function (event) {
          // Escape inside a list box only dismisses that list's native dropdown.
          if (event.key !== 'Escape' || event.target.tagName === 'SELECT' ||
              typeof panel.hidePopover !== 'function' || !panel.matches(':popover-open')) return;
          event.preventDefault(); panel.hidePopover(); trigger.focus();
        });
        listen(panel, 'beforetoggle', function (event) {
          if (event.newState === 'open') {
            if (window.tsjWorkbenchOverlayOpen || panel.style.display === 'none') event.preventDefault();
            else positionNativeTool(tool);
          }
        });
      }
      tool.trigger.hidden = panel.style.display === 'none';
      if (tool.trigger.hidden && typeof panel.hidePopover === 'function' && panel.matches(':popover-open')) panel.hidePopover();
    });
    // GWT leaves layout rows behind for setVisible(false). Collapse only those
    // empty native rows so hidden legacy widgets cannot pad the instrument strip.
    if (!toolbarHost.tBodies[0]) return;
    Array.prototype.forEach.call(toolbarHost.tBodies[0].rows, function (row) {
      var visible = Array.prototype.some.call(row.cells[0].children, function (node) {
        return !node.hidden && node.style.display !== 'none';
      });
      toolbarClass(row, 'tsj-toolbar-empty', !visible);
    });
  }
  function scheduleNativeTools() {
    if (toolbarQueued) return;
    toolbarQueued = true;
    var owner = bridge;
    toolbarTimer = window.setTimeout(function () {
      toolbarQueued = false; toolbarTimer = null;
      if (ownsBridge(owner)) updateNativeTools();
    }, 0);
  }
  function mountShell() {
    var anchor = document.querySelector('.tsj-meter-panel');
    if (anchor && anchor.parentNode && shell.parentNode !== anchor.parentNode) {
      anchor.parentNode.insertBefore(shell, anchor);
      toolbarClass(anchor.parentNode, 'tsj-workbench-toolbar-cell', true);
      var table = anchor.parentNode.closest('table');
      if (table) {
        toolbarClass(table, 'tsj-workbench-toolbar-host', true);
        if (table !== toolbarHost) {
          if (toolbarObserver) toolbarObserver.disconnect();
          releaseNativeTools(); toolbarHost = table;
          if (window.MutationObserver) {
            var owner = bridge;
            toolbarObserver = new window.MutationObserver(function (changes) {
              if (!ownsBridge(owner)) return;
              if (changes.some(function (change) {
                return change.type === 'attributes' || Array.prototype.some.call(change.addedNodes, function (node) { return node.nodeType === 1; }) ||
                  Array.prototype.some.call(change.removedNodes, function (node) { return node.nodeType === 1; });
              })) scheduleNativeTools();
            });
            toolbarObserver.observe(table, { childList: true, subtree: true, attributes: true, attributeFilter: ['style'] });
          }
        }
        updateNativeTools();
      }
    } else if (!shell.isConnected) document.body.appendChild(shell);
    shell.classList.toggle('tsj-product-floating', shell.parentNode === document.body);
  }
  function initialize() {
    var nextBridge = window.tsjProduct;
    if (!nextBridge || !document.body || typeof nextBridge.available !== 'function' || nextBridge.available() !== true) return false;
    // A successor cannot reuse callbacks or modal state belonging to this owner.
    if (bridge && bridge !== nextBridge) return false;
    bridge = nextBridge;
    if (shell) return true;
    bodyClassWasPresent = document.body.classList.contains('tsj-workbench-ui');
    savedScreenAttribute = document.body.getAttribute('data-player-screen');
    document.body.classList.add('tsj-workbench-ui');
    loadSettings();
    shell = element('div', undefined, 'tsj-workbench-shell');
    var brand = append(shell, 'header', undefined, 'tsj-workbench-brand');
    icon(brand, 'board');
    var brandText = append(brand, 'div');
    append(brandText, 'strong', 'TroubleshootJS');
    append(brandText, 'span', 'ELECTRONICS WORKBENCH');
    append(brand, 'span', 'ALPHA', 'tsj-alpha-badge');
    var nav = append(shell, 'nav', undefined, 'tsj-ui-strip'); nav.setAttribute('aria-label', 'Workbench navigation');
    controls.menu = button(nav, 'Main menu', function () { invoke(snapshot.token, 0, 'menu'); });
    icon(controls.menu, 'menu');
    controls.shop = button(nav, 'Shop', function () { openAuxiliary('Shop'); });
    icon(controls.shop, 'shop');
    icon(button(nav, 'Resources', function () { openAuxiliary('Resources'); }), 'resources');
    icon(button(nav, 'Settings', function () { openAuxiliary('Settings'); }), 'settings');
    controls.retest = button(nav, 'Run customer retest', function () { invoke(snapshot.token, 0, 'retest'); }, 'tsj-product-button tsj-product-primary');
    icon(controls.retest, 'retest');
    shellStatus = append(shell, 'p', undefined, 'tsj-product-notice'); shellStatus.setAttribute('role', 'status');
    overlay = element('div', undefined, 'tsj-ui-overlay'); overlay.hidden = true;
    dialog = append(overlay, 'section', undefined, 'tsj-ui-dialog'); dialog.tabIndex = -1;
    dialog.setAttribute('role', 'dialog'); dialog.setAttribute('aria-modal', 'true'); dialog.setAttribute('aria-labelledby', 'tsj-product-heading');
    var header = append(dialog, 'header', undefined, 'tsj-ui-dialog-header');
    heading = append(header, 'h2'); heading.id = 'tsj-product-heading';
    closeButton = button(header, 'Close', closeAuxiliary, 'tsj-product-button tsj-ui-close');
    modalStatus = append(dialog, 'p', undefined, 'tsj-product-notice'); modalStatus.setAttribute('role', 'status'); modalStatus.setAttribute('aria-live', 'polite');
    content = append(dialog, 'div', undefined, 'tsj-product-content');
    document.body.appendChild(overlay); mountShell(); installLifecycleListeners();
    ['click', 'dblclick', 'contextmenu', 'pointerdown', 'pointerup', 'mousedown', 'mouseup', 'wheel'].forEach(function (name) {
      listen(overlay, name, function (event) { event.stopPropagation(); });
    });
    return true;
  }
  function render() {
    if (!initialize()) return;
    var next = bridge.snapshot(auxiliary === 'Shop');
    if (snapshot && (snapshot.token !== next.token || snapshot.screen !== next.screen)) {
      closeNativeTools();
      auxiliary = ''; localMessage = ''; invalidateView(); renderedKey = '';
      savedContent = null; savedStart = null; auxiliaryFocus = null;
    }
    snapshot = next; mountShell();
    document.body.setAttribute('data-player-screen', snapshot.screen);
    if (window.tsjTrayDrawer) window.tsjTrayDrawer.sync(snapshot);
    if (window.tsjBenchInstruments) window.tsjBenchInstruments.mount(snapshot);
    if ((snapshot.screen === 'PREPARING' || snapshot.screen === 'RETEST') && progressTimer === null)
      {
        var owner = bridge;
        progressTimer = window.setInterval(function () { if (ownsBridge(owner)) schedule(); }, 300);
      }
    else if (snapshot.screen !== 'PREPARING' && snapshot.screen !== 'RETEST' && progressTimer !== null) {
      window.clearInterval(progressTimer); progressTimer = null;
    }
    controls.retest.disabled = snapshot.screen !== 'WORKBENCH' || !snapshot.ready || snapshot.completed;
    controls.shop.disabled = snapshot.screen !== 'WORKBENCH';
    controls.menu.disabled = snapshot.screen === 'PREPARING' || snapshot.screen === 'RETEST';
    setText(shellStatus, localMessage || snapshot.notice || snapshot.message);
    var page = auxiliary || (snapshot.screen === 'WORKBENCH' ? '' : snapshot.screen);
    dialog.classList.toggle('tsj-store-dialog', page === 'Shop');
    var key = page + ':' + snapshot.token + ':' + (privateSession() ? 'private' : 'normal');
    if (!page) {
      if (window.tsjWorkbenchOverlayOpen) hideOverlay();
      renderedKey = key; return;
    }
    if (key !== renderedKey) {
      invalidateView(); lease = bridge.openView();
      content.replaceChildren(); controls.shopList = null; controls.start = null; controls.progress = null;
      closeButton.hidden = !auxiliary;
      var titles = { MENU: 'TroubleshootJS · Desktop alpha', PREPARING: 'Preparing board', TICKET: 'Customer ticket', RETEST: 'Running customer retest', RESULTS: 'Customer retest passed', ERROR: 'Board preparation failed' };
      setText(heading, titles[page] || page);
      if (!auxiliary && savedContent) {
        savedContent.forEach(function (node) { content.appendChild(node); });
        controls.start = savedStart; savedContent = null; savedStart = null;
        // Restored menu fields retain their values; file controls need this new lease.
        var retainedSession = content.querySelector('.tsj-product-session');
        if (retainedSession) retainedSession.replaceWith(sessionControls(element('div')));
      }
      else if (page === 'MENU') menu(content);
      else if (page === 'TICKET') ticket(content);
      else if (page === 'RESULTS') results(content);
      else if (page === 'Shop') shop(content);
      else if (page === 'Resources') resources(content);
      else if (page === 'Settings') settingsPage(content);
      else if (page === 'PREPARING') {
        progressView(content);
        append(content, 'p', 'Testing the real circuit before it reaches your bench. Larger and timing boards can take a minute or more. The bar tracks completed stages, not an estimated wait.' + (privateSession() ? ' Keep this qualification view in the foreground during preparation.' : ' Switching away pauses preparation until you return.'), 'tsj-product-hint');
        actionButton(content, 'Cancel preparation', 'cancel');
      } else if (page === 'RETEST') append(content, 'p', 'Checking the live board against the customer’s required behavior.');
      else {
        append(content, 'p', privateSession() ? 'This private board is retained. Return to the board or close the qualification session through its owner.' :
          'The previous board, if any, is retained. Use the main menu to choose another seed or enter a supported current replay.');
        actionButton(content, 'Main menu', 'menu');
        if (snapshot.hasBoard) actionButton(content, 'Resume previous board', 'resume');
        identity(content);
      }
      renderedKey = key; showOverlay(); content.scrollTop = 0; focusDialog();
    }
    if (page === 'MENU') updateSessionControls();
    if (page === 'Shop') updateShop();
    if (page === 'PREPARING') updateProgress();
    if (controls.start) controls.start.disabled = !snapshot.ready;
    setText(modalStatus, page === 'Shop' ? localMessage : localMessage || snapshot.notice || snapshot.message);
  }
  function schedule() {
    var owner = window.tsjProduct;
    if (queued && queuedOwner === owner) return;
    if (renderTimer !== null) window.clearTimeout(renderTimer);
    queued = true; queuedOwner = owner;
    renderTimer = window.setTimeout(function () {
      queued = false; renderTimer = null;
      if (window.tsjProduct !== owner) return;
      render();
      if (shell && discovery) { discovery.disconnect(); discovery = null; }
    }, 0);
  }
  function teardown(expected) {
    // Availability is already revoked by Java. Cleanup therefore checks identity.
    if (!expected || window.tsjProduct !== expected || (bridge && bridge !== expected)) return false;
    if (renderTimer !== null) window.clearTimeout(renderTimer);
    if (toolbarTimer !== null) window.clearTimeout(toolbarTimer);
    if (progressTimer !== null) window.clearInterval(progressTimer);
    renderTimer = toolbarTimer = progressTimer = null;
    queued = toolbarQueued = false; queuedOwner = null;
    if (discovery) discovery.disconnect(); discovery = null;
    document.removeEventListener('DOMContentLoaded', start);
    if (!bridge) return !document.querySelector('.tsj-workbench-shell, .tsj-ui-overlay');
    invalidateView(); restoreBackground(); releaseNativeTools(); removeListeners();
    if (window.tsjTrayDrawer) window.tsjTrayDrawer.sync(null);
    if (toolbarObserver) toolbarObserver.disconnect(); toolbarObserver = null;
    backgroundObserver = null; toolbarHost = null;
    toolbarClasses.forEach(function (item) { item.node.classList.toggle(item.name, item.present); });
    toolbarClasses = [];
    if (overlay) overlay.remove(); if (shell) shell.remove();
    window.tsjWorkbenchOverlayOpen = false;
    document.body.classList.toggle('tsj-workbench-ui', bodyClassWasPresent);
    if (savedScreenAttribute === null) document.body.removeAttribute('data-player-screen');
    else document.body.setAttribute('data-player-screen', savedScreenAttribute);
    shell = overlay = dialog = content = heading = closeButton = modalStatus = shellStatus = null;
    snapshot = bridge = null; controls = {}; shopRows = []; shopCategories = [];
    shopSignature = shopCategory = auxiliary = renderedKey = localMessage = '';
    savedContent = savedStart = returnFocus = auxiliaryFocus = null; sessionSaving = false;
    return true;
  }
  window.tsjProductTeardown = teardown;
  window.tsjProductRefresh = schedule;
  function start() {
    document.removeEventListener('DOMContentLoaded', start);
    if (!document.body) return;
    schedule();
    if (!window.tsjProduct && window.MutationObserver) {
      discovery = new window.MutationObserver(function () { if (window.tsjProduct) schedule(); });
      discovery.observe(document.body, { childList: true, subtree: true });
    }
  }
  function installLifecycleListeners() {
    listen(document, 'keydown', function (event) {
      if (!window.tsjWorkbenchOverlayOpen) return;
      if (event.key === 'Escape') {
        event.preventDefault(); closeAuxiliary(); // Blocking session screens require an explicit action.
      } else if ((event.key === 'Enter' || event.key === ' ') &&
          document.activeElement.tagName === 'BUTTON' && dialog.contains(document.activeElement)) {
        // GWT also handles document keys. Activate once here and suppress its
        // native duplicate, including repeated keydown while Space is held.
        event.preventDefault();
        if (!event.repeat && !document.activeElement.disabled) document.activeElement.click();
      } else if (event.key === 'Tab') {
        var nodes = focusable(), index = nodes.indexOf(document.activeElement);
        if (!nodes.length) { event.preventDefault(); dialog.focus(); }
        else if (event.shiftKey && index <= 0) { event.preventDefault(); nodes[nodes.length - 1].focus(); }
        else if (!event.shiftKey && (index < 0 || index === nodes.length - 1)) { event.preventDefault(); nodes[0].focus(); }
      }
      event.stopImmediatePropagation();
    }, true);
    ['keypress', 'keyup'].forEach(function (name) {
      listen(document, name, function (event) { if (window.tsjWorkbenchOverlayOpen) event.stopImmediatePropagation(); }, true);
    });
    listen(document, 'focusin', function (event) {
      if (window.tsjWorkbenchOverlayOpen && dialog && !dialog.contains(event.target)) {
        focusDialog(); return;
      }
      revealFocusedToolbarControl(event.target);
    }, true);
    listen(window, 'blur', function () {
      // Closing Shop revokes retained acquisition callbacks across lost window focus.
      if (auxiliary === 'Shop') closeAuxiliary();
      closeNativeTools();
    });
    listen(window, 'resize', closeNativeTools);
    listen(window, 'beforeunload', warnBeforeUnload);
    listen(window, 'pagehide', cancelSessionTransport);
  }
  function warnBeforeUnload(event) {
    if (!ownsBridge(bridge)) return;
    var current;
    try { current = bridge.snapshot(false); }
    catch (ignore) { return; }
    if (!current) return;
    var activeJob = current.screen === 'PREPARING' || current.screen === 'RETEST';
    // A ticket remains valuable work while it is on the bench or parked in
    // the menu after Resume/Back. RESULTS is deliberately terminal: success
    // must not be described as unfinished work.
    var retainedUnfinishedBoard = current.hasBoard === true && current.completed !== true &&
      current.screen !== 'RESULTS' && current.screen !== 'PREPARING' && current.screen !== 'RETEST';
    if (!activeJob && !retainedUnfinishedBoard) return;
    var message = activeJob
      ? 'A board preparation or customer retest is still running. Leaving may interrupt it.'
      : 'This board still has unfinished work. Leaving may lose your progress.';
    event.preventDefault();
    event.returnValue = message;
    return message;
  }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', start);
  else start();
}(window, document));
