#!/usr/bin/env node
// WCAG contrast for Android colour resources.
// Usage:
//   node contrast.js <colors.xml> [more.xml...] [--fg a,b] [--bg c,d]
//   node contrast.js --pair "#FFFFFF" "#FF8A00"
// Without --fg/--bg every opaque colour is tried against every other one.

const fs = require('fs');

const AA_TEXT = 4.5;
const AA_LARGE = 3.0;

function parseHex(hex) {
  let h = hex.trim().replace('#', '');
  if (h.length === 3 || h.length === 4) h = h.split('').map(c => c + c).join('');
  if (h.length === 6) h = 'FF' + h;
  if (h.length !== 8 || /[^0-9a-f]/i.test(h)) return null;
  const n = parseInt(h, 16);
  return { a: ((n >>> 24) & 255) / 255, r: (n >>> 16) & 255, g: (n >>> 8) & 255, b: n & 255 };
}

function composite(fg, bg) {
  const mix = (f, b) => Math.round(f * fg.a + b * (1 - fg.a));
  return { a: 1, r: mix(fg.r, bg.r), g: mix(fg.g, bg.g), b: mix(fg.b, bg.b) };
}

function luminance({ r, g, b }) {
  const lin = c => {
    const s = c / 255;
    return s <= 0.03928 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
  };
  return 0.2126 * lin(r) + 0.7152 * lin(g) + 0.0722 * lin(b);
}

function ratio(fg, bg) {
  const solidFg = fg.a < 1 ? composite(fg, bg) : fg;
  const l1 = luminance(solidFg);
  const l2 = luminance(bg);
  return (Math.max(l1, l2) + 0.05) / (Math.min(l1, l2) + 0.05);
}

function verdict(r) {
  if (r >= AA_TEXT) return 'AA text';
  if (r >= AA_LARGE) return 'large/UI only';
  return 'FAIL';
}

function readColors(files) {
  const raw = {};
  for (const file of files) {
    const xml = fs.readFileSync(file, 'utf8');
    for (const m of xml.matchAll(/<color\s+name="([^"]+)"[^>]*>\s*([^<\s]+)\s*<\/color>/g)) {
      raw[m[1]] = m[2];
    }
  }
  const resolve = (name, depth = 0) => {
    const v = raw[name];
    if (v === undefined || depth > 10) return null;
    if (v.startsWith('@color/')) return resolve(v.slice(7), depth + 1);
    if (v.startsWith('@android:color/')) return null;
    return parseHex(v);
  };
  const colors = {};
  for (const name of Object.keys(raw)) {
    const c = resolve(name);
    if (c) colors[name] = c;
  }
  return colors;
}

function listArg(args, flag) {
  const i = args.indexOf(flag);
  return i >= 0 && args[i + 1] ? args[i + 1].split(',').map(s => s.trim()) : null;
}

function main() {
  const args = process.argv.slice(2);
  if (args[0] === '--pair') {
    const fg = parseHex(args[1] || '');
    const bg = parseHex(args[2] || '');
    if (!fg || !bg) {
      console.error('Usage: --pair "#RRGGBB" "#RRGGBB"');
      process.exit(2);
    }
    const r = ratio(fg, bg);
    console.log(`${args[1]} on ${args[2]}: ${r.toFixed(2)}:1  ${verdict(r)}`);
    return;
  }

  const files = args.filter((a, i) => !a.startsWith('--') && !(i > 0 && args[i - 1].startsWith('--')));
  if (files.length === 0) {
    console.error('Usage: node contrast.js <colors.xml> [more.xml...] [--fg a,b] [--bg c,d]');
    process.exit(2);
  }
  const colors = readColors(files);
  const fgNames = listArg(args, '--fg') || Object.keys(colors);
  const bgNames = (listArg(args, '--bg') || Object.keys(colors)).filter(n => colors[n] && colors[n].a === 1);
  const missing = [...fgNames, ...bgNames].filter(n => !colors[n]);
  if (missing.length) console.error(`Unknown or unresolvable colours: ${missing.join(', ')}`);

  const rows = [];
  for (const bg of bgNames) {
    for (const fg of fgNames) {
      if (fg === bg || !colors[fg]) continue;
      rows.push({ fg, bg, r: ratio(colors[fg], colors[bg]) });
    }
  }
  rows.sort((a, b) => a.bg.localeCompare(b.bg) || b.r - a.r);
  console.log('| foreground | background | ratio | verdict |');
  console.log('|---|---|---|---|');
  for (const { fg, bg, r } of rows) console.log(`| ${fg} | ${bg} | ${r.toFixed(2)}:1 | ${verdict(r)} |`);
}

main();
