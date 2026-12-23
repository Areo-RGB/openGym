import test from 'node:test'
import assert from 'node:assert/strict'
import { zipStore, readZip } from '../../frontend/src/lib/zip.js'
import { CATALOGUE_ARCHIVE_LIMITS, MAX_CATALOGUE_JSON_BYTES } from '../../frontend/src/lib/catalogue-archive-limits.js'

test('catalogue archives can use a larger entry limit without changing backup limits', async () => {
  const entries = [
    { name: 'catalogue.json', blob: new Blob(['{"version":1}']) },
    { name: 'media/still/0025.webp', blob: new Blob(['image']) }
  ]
  await assert.rejects(zipStore(entries, { maxEntries: 1 }), /too-many/)
  const zip = await zipStore(entries, { maxEntries: 10000 })
  await assert.rejects(readZip(zip, { maxEntries: 1 }), /too-many/)
  const result = await readZip(zip, { maxEntries: 10000 })
  assert.deepEqual(result.map(e => e.name), entries.map(e => e.name))
  assert.equal(await result[0].blob.text(), '{"version":1}')
  assert.equal(await result[1].blob.text(), 'image')
})

test('catalogue archives can opt into a larger data limit', async () => {
  const entries = [{ name: 'catalogue.json', blob: new Blob(['12345']) }]
  await assert.rejects(zipStore(entries, { maxTotal: 4 }), /too-large/)
  const zip = await zipStore(entries, { maxTotal: 5 })
  await assert.rejects(readZip(zip, { maxTotal: 4 }), /too-large/)
  assert.equal((await readZip(zip, { maxTotal: 5 })).length, 1)
})

test('a full catalogue can contain more than ten thousand media files', async () => {
  const blob = new Blob([])
  const entries = Array.from({ length: 13108 }, (_, i) => ({ name: `media/${i}.webp`, blob }))
  const zip = await zipStore(entries, CATALOGUE_ARCHIVE_LIMITS)
  assert.equal((await readZip(zip, CATALOGUE_ARCHIVE_LIMITS)).length, entries.length)
  await assert.rejects(readZip(zip), /too-many/)
})

test('metadata limit accommodates the full source catalogue', () => {
  assert.ok(MAX_CATALOGUE_JSON_BYTES >= 33_990_013)
})
