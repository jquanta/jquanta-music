// The pieces on the homepage. Draws every piece from its notes, and plays it if you click.
// While it plays, the notes that you have not heard yet are gray, and its dot on the line is bigger
const COLORS = ['#3b6ea5', '#c2571a', '#2f8f4e', '#5a4a8a', '#d99a10', '#4a90d9', '#8a9099', '#b0487a'];
const VOLUME = { pp: .3, p: .42, mp: .55, mf: .7, f: .85, ff: 1 };
let playing = null;

function load(name) {
  const { bpm, beats, loud, notes } = PIECES[name];
  const list = [];
  for (let i = 0; i < notes.length; i += 5) {
    const [start, length, key, voice, held] = notes.slice(i, i + 5);
    list.push({ start, length, key, voice, held });
  }
  list.sort((a, b) => a.start - b.start);
  // At a fermata, everybody waits: we make that moment twice as long
  const waits = [];
  for (const n of list.filter(n => n.held)) {
    const same = waits.find(w => w.start < n.start + n.length && n.start < w.end);
    if (same) { same.start = Math.max(same.start, n.start); same.end = Math.min(same.end, n.start + n.length); }
    else waits.push({ start: n.start, end: n.start + n.length });
  }
  const time = beat => (beat + waits.reduce((sum, w) => sum + Math.min(Math.max(beat - w.start, 0), w.end - w.start), 0)) * 60 / bpm;
  for (const n of list) { n.from = time(n.start); n.to = time(n.start + n.length); }
  return { list, loud, seconds: time(beats) };
}

function volume(piece, note) {
  let now = VOLUME.mf;
  for (const [voice, start, length, to] of piece.loud) {
    if (voice !== note.voice || start > note.start) continue;
    const part = length ? Math.min(1, (note.start - start) / length) : 1;
    now += (VOLUME[to] - now) * part;
  }
  return now;
}

// The first 80 points are for the round button
function draw(canvas, piece, second) {
  const g = canvas.getContext('2d'), w = canvas.width, h = canvas.height;
  const keys = piece.list.map(n => n.key), low = Math.min(...keys), high = Math.max(...keys);
  const x = s => 80 + s / piece.seconds * (w - 104), step = Math.min(18, (h - 60) / (high - low + 1));
  const top = (h - step * (high - low + 1)) / 2;
  g.fillStyle = '#f4f7fb'; g.fillRect(0, 0, w, h);
  for (const n of piece.list) {
    g.fillStyle = second < 0 || n.from <= second ? COLORS[n.voice % COLORS.length] : '#b9c1cc';
    const wide = Math.max(4, x(n.to) - x(n.from) - (x(n.to) - x(n.from) > 7 ? 2 : 0));
    g.beginPath(); g.roundRect(x(n.from), top + (high - n.key) * step, wide, Math.max(6, step - 1), 3); g.fill();
  }
  if (second >= 0) { g.fillStyle = '#b8431f'; g.fillRect(x(second), 12, 3, h - 24); }
}

function sound(audio, out, note, at, loud) {
  const tone = audio.createOscillator(), gain = audio.createGain(), length = Math.max(.12, note.to - note.from);
  tone.type = 'triangle';
  tone.frequency.value = 440 * 2 ** ((note.key - 69) / 12);
  gain.gain.setValueAtTime(0, at);
  gain.gain.linearRampToValueAtTime(.22 * loud, at + .012);
  gain.gain.exponentialRampToValueAtTime(.05 * loud, at + Math.max(length, .4));
  gain.gain.setTargetAtTime(0, at + length, .05);
  tone.connect(gain).connect(out);
  tone.start(at); tone.stop(at + Math.max(length, .4) + .4);
}

// The dot of a piece in the history of music
function dot(button) {
  return document.querySelector(`.history a[href="#${button.closest('li').id}"]`);
}

function stop() {
  if (!playing) return;
  clearInterval(playing.timer);
  playing.audio.close();
  playing.button.classList.remove('on');
  playing.button.setAttribute('aria-pressed', 'false');
  dot(playing.button)?.classList.remove('on');
  draw(playing.canvas, playing.piece, -1);
  playing = null;
}

function play(button, canvas, piece) {
  const again = playing?.button === button;
  stop();
  if (again) return;
  const audio = new AudioContext(), out = audio.createDynamicsCompressor(), begin = audio.currentTime + .15;
  out.connect(audio.destination);
  button.classList.add('on');
  button.setAttribute('aria-pressed', 'true');
  dot(button)?.classList.add('on');
  let next = 0;
  const tick = () => {
    const now = audio.currentTime - begin;
    // Only the notes of the next half second, so a long piece starts right away
    while (next < piece.list.length && piece.list[next].from < now + .5) {
      const n = piece.list[next++];
      sound(audio, out, n, Math.max(audio.currentTime, begin + n.from), volume(piece, n));
    }
    if (now > piece.seconds + .6) return stop();
    draw(canvas, piece, Math.max(0, now));
  };
  playing = { button, canvas, piece, audio, timer: setInterval(tick, 40) };
  tick();
}

for (const button of document.querySelectorAll('[data-piece]')) {
  const canvas = button.querySelector('canvas'), piece = load(button.dataset.piece);
  canvas.width = 640; canvas.height = 360;
  draw(canvas, piece, -1);
  button.addEventListener('click', () => play(button, canvas, piece));
}

// The history of music shows one period at a time. Without JavaScript, all periods are simply below each other
const eras = [...document.querySelectorAll('.era')];

function openEra(era) {
  if (playing && !era.contains(playing.button)) stop();
  for (const other of eras) {
    other.hidden = other !== era;
    const row = document.querySelector(`.history .open[href="#${other.id}"]`);
    if (other === era) row.setAttribute('aria-current', 'true'); else row.removeAttribute('aria-current');
  }
}

// A link to a period opens it, and a link to a piece opens its period
function eraFromAddress() {
  const place = location.hash.length > 1 && document.getElementById(location.hash.slice(1));
  const era = place && place.closest('.era');
  if (!era) return;
  openEra(era);
  place.scrollIntoView();
}

for (const link of document.querySelectorAll('.history a')) {
  link.addEventListener('click', event => {
    event.preventDefault();
    const place = document.querySelector(link.hash), era = place.closest('.era');
    openEra(era);
    history.replaceState(null, '', link.hash);
    if (link.classList.contains('dot')) place.querySelector('.play').click();
    // On a small screen, the period is far below the row that you clicked
    if (era.getBoundingClientRect().top > innerHeight * .7) era.scrollIntoView({ behavior: 'smooth' });
  });
}

openEra(eras.find(era => era.querySelector('.play')));
eraFromAddress();
addEventListener('hashchange', eraFromAddress);
