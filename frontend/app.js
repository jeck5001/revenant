'use strict';

// Mirrors the Java DiagnosisEngine rules so the demo runs standalone.
const TIME_BUDGET_MS = 2000;

function isWellFormed(payload) {
  if (!payload) return false;
  const trimmed = payload.trim();
  const opens = (trimmed.match(/\{/g) || []).length;
  const closes = (trimmed.match(/\}/g) || []).length;
  return trimmed.startsWith('{') && trimmed.endsWith('}') && opens === closes;
}

function diagnose(letter) {
  if (letter.keyAlreadyProcessed) {
    return { cause: 'DUPLICATE_DELIVERY', evidence: `Key ${letter.key} was already processed successfully.`, fix: 'Skip replay; mark as duplicate and drop.' };
  }
  if (!isWellFormed(letter.payload)) {
    return { cause: 'POISON_PAYLOAD', evidence: `Payload is not well-formed JSON: ${letter.payload.slice(0, 60)}`, fix: 'Repair the payload (close truncated JSON) and replay.' };
  }
  if (letter.payloadVersion !== letter.consumerVersion) {
    return { cause: 'SCHEMA_MISMATCH', evidence: `Payload schema v${letter.payloadVersion} does not match consumer schema v${letter.consumerVersion}.`, fix: `Migrate the payload to schema v${letter.consumerVersion} and replay.` };
  }
  if (letter.processingMillis > TIME_BUDGET_MS) {
    return { cause: 'TIMEOUT', evidence: `Processing took ${letter.processingMillis} ms, over the ${TIME_BUDGET_MS} ms budget.`, fix: 'Replay with an extended timeout budget.' };
  }
  return { cause: 'UNKNOWN', evidence: `No rule matched. Last error: ${letter.error}`, fix: 'Inspect manually before replaying.' };
}

const topics = ['orders', 'payments', 'notifications'];
let seq = 1000;
const processedKeys = new Set();
const graveyard = new Map();
const metrics = { processed: 0, buried: 0, resurrected: 0 };

function nextEvent() {
  seq += 1;
  const topic = topics[Math.floor(Math.random() * topics.length)];
  const key = `${topic.slice(0, 3)}-${seq}`;
  const roll = Math.random();
  const base = { id: `dl-${seq}`, topic, key, payloadVersion: 2, consumerVersion: 2, processingMillis: 80 + Math.floor(Math.random() * 200), keyAlreadyProcessed: false, attempts: 1 };
  if (roll < 0.55) return { ...base, payload: `{"amount": ${seq % 97}.5}`, error: null };
  if (roll < 0.68) return { ...base, payload: `{"amount": ${seq % 97}.5, "currency": "USD"`, error: 'Unexpected end of input' };
  if (roll < 0.79) return { ...base, payload: `{"amount": ${seq % 97}}`, payloadVersion: 1, error: 'Unknown field: amount (expected total)' };
  if (roll < 0.9) return { ...base, payload: `{"to": "user${seq}@example.com"}`, processingMillis: 9000 + Math.floor(Math.random() * 4000), error: 'SMTP timeout' };
  const dupKey = processedKeys.size ? [...processedKeys][Math.floor(Math.random() * processedKeys.size)] : key;
  return { ...base, key: dupKey, payload: `{"amount": ${seq % 97}.5}`, keyAlreadyProcessed: processedKeys.has(dupKey), error: 'Duplicate key' };
}

function renderMetrics() {
  document.getElementById('m-processed').textContent = metrics.processed;
  document.getElementById('m-buried').textContent = metrics.buried;
  document.getElementById('m-resurrected').textContent = metrics.resurrected;
}

function renderGraveyard() {
  const el = document.getElementById('graveyard');
  el.innerHTML = '';
  for (const letter of graveyard.values()) {
    const d = diagnose(letter);
    const stone = document.createElement('div');
    stone.className = 'tombstone';
    stone.innerHTML = `<div class="rip">R I P</div><div class="key">${letter.key}</div><div class="cause">${d.cause.replaceAll('_', ' ')}</div>`;
    stone.addEventListener('click', () => showAutopsy(letter.id));
    el.appendChild(stone);
  }
}

function showAutopsy(id) {
  const letter = graveyard.get(id);
  if (!letter) return;
  const d = diagnose(letter);
  const el = document.getElementById('autopsy');
  el.innerHTML = `
    <div class="cause-title">${d.cause.replaceAll('_', ' ')}</div>
    <p><strong>Evidence:</strong> ${d.evidence}</p>
    <p><strong>Suggested fix:</strong> ${d.fix}</p>
    <code>${letter.payload}</code>
    <button id="resurrect-btn">Resurrect</button>
    <p id="resurrect-result"></p>`;
  document.getElementById('resurrect-btn').addEventListener('click', () => resurrect(id));
}

function resurrect(id) {
  const letter = graveyard.get(id);
  if (!letter) return;
  const d = diagnose(letter);
  const result = document.getElementById('resurrect-result');
  if (d.cause === 'UNKNOWN') {
    result.innerHTML = '<span class="result-dead">Still dead. Manual inspection required.</span>';
    return;
  }
  graveyard.delete(id);
  metrics.resurrected += 1;
  metrics.buried = graveyard.size;
  processedKeys.add(letter.key);
  result.innerHTML = '<span class="result-alive">It lives. Message replayed successfully.</span>';
  renderGraveyard();
  renderMetrics();
}

function tick() {
  const event = nextEvent();
  const stream = document.getElementById('stream');
  const li = document.createElement('li');
  if (!event.error) {
    metrics.processed += 1;
    processedKeys.add(event.key);
    li.className = 'ok';
    li.textContent = `${event.topic} ${event.key} processed`;
  } else {
    graveyard.set(event.id, event);
    metrics.buried = graveyard.size;
    li.className = 'dead';
    li.textContent = `${event.topic} ${event.key} died: ${event.error}`;
  }
  stream.prepend(li);
  while (stream.children.length > 14) stream.lastChild.remove();
  renderGraveyard();
  renderMetrics();
}

renderMetrics();
setInterval(tick, 1600);
tick();
