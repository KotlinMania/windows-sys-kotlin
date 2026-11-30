import assert from 'node:assert/strict';
import { createHash } from 'node:crypto';
import {
  copyFileSync, mkdirSync, readFileSync, realpathSync, writeFileSync,
} from 'node:fs';
import { createRequire } from 'node:module';
import { basename, dirname, join, relative, resolve, sep } from 'node:path';

const name = '@kotlinmania/windowssys-native-bindings';
const addonName = 'windowssys.win32-x64.node';

function verifyPe(data) {
  assert.equal(data.toString('ascii', 0, 2), 'MZ');
  const pe = data.readUInt32LE(0x3c);
  assert.equal(data.toString('ascii', pe, pe + 4), 'PE\0\0');
  assert.equal(data.readUInt16LE(pe + 4), 0x8664, 'Expected a Windows x64 addon');
  const opt = pe + 24;
  assert.equal(data.readUInt16LE(opt), 0x20b);
  const sections = opt + data.readUInt16LE(pe + 20);
  function offsetOf(rva) {
    for (let i = 0; i < data.readUInt16LE(pe + 6); i++) {
      const at = sections + 40 * i;
      const va = data.readUInt32LE(at + 12);
      if (rva >= va && rva - va < data.readUInt32LE(at + 16)) {
        return data.readUInt32LE(at + 20) + rva - va;
      }
    }
    throw Error('PE import RVA outside file sections');
  }
  const imports = offsetOf(data.readUInt32LE(opt + 120));
  const libraries = [];
  for (let at = imports; data.readUInt32LE(at + 12); at += 20) {
    const start = offsetOf(data.readUInt32LE(at + 12));
    const end = data.indexOf(0, start);
    assert.ok(end > start, 'Invalid PE import name');
    libraries.push(data.toString('ascii', start, end).toLowerCase());
  }
  assert.ok(libraries.length, 'Expected a nonempty PE import table');
  assert.ok(!libraries.some((dll) => /^(vcruntime|msvcp|msvcr|concrt)/.test(dll)),
    `Addon requires an external MSVC redistributable: ${libraries.join(', ')}`);
  return libraries;
}

const [action, target, version, runtimeTree, source] = process.argv.slice(2);
assert.match(version, /^\d+\.\d+\.\d+(?:-[\w.-]+)?$/);
assert.match(runtimeTree, /^[0-9a-f]{40}$/);
if (action === 'stage') {
  const data = readFileSync(source);
  const imports = verifyPe(data);
  mkdirSync(target, { recursive: true });
  copyFileSync(source, join(target, addonName));
  writeFileSync(join(target, 'index.cjs'), `
'use strict';
if (process.platform !== 'win32' || process.arch !== 'x64') {
  throw new Error('${name} requires Windows x64 Node.js');
}
module.exports = require('./${addonName}');
`.trimStart());
  writeFileSync(join(target, 'package.json'), JSON.stringify({
    name, version, main: 'index.cjs', engines: { node: '>=24' },
    files: ['index.cjs', addonName], license: 'MIT',
    kotlinmania: { runtimeTree, addonSha256: createHash('sha256').update(data).digest('hex') },
  }, null, 2) + '\n');
  console.log(`Windows x64 import table: ${imports.join(', ')}`);
} else if (action === 'smoke') {
  assert.equal(process.platform, 'win32');
  assert.equal(process.arch, 'x64');
  const root = realpathSync(target);
  const req = createRequire(resolve(root, 'consumer.cjs'));
  const main = realpathSync(req.resolve(name));
  assert.equal(basename(main), 'index.cjs');
  assert.ok(relative(root, main).startsWith(`node_modules${sep}`), 'Addon resolved outside the consumer');
  const pkgDir = dirname(main);
  const manifest = JSON.parse(readFileSync(join(pkgDir, 'package.json'), 'utf8'));
  const addon = readFileSync(join(pkgDir, addonName));
  assert.equal(manifest.name, name);
  assert.equal(manifest.version, version);
  assert.equal(manifest.kotlinmania.runtimeTree, runtimeTree);
  assert.equal(manifest.kotlinmania.addonSha256, createHash('sha256').update(addon).digest('hex'));
  verifyPe(addon);
  const ffi = req(name);
  assert.equal(ffi.windowssysWindowsWin32SystemThreadingGetCurrentProcessId(), process.pid);
  assert.equal(typeof ffi.windowssysWindowsWin32StorageFilesystemSetFilePointerEx, 'function');
  assert.equal(typeof ffi.windowssysWindowsWin32StorageFilesystemReadFile, 'function');
  console.log(`Clean install verified: ${name}@${version} on ${process.platform}-${process.arch}`);
} else {
  throw Error('Specify stage or smoke');
}
