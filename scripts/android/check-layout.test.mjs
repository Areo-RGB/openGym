import test from 'node:test'
import assert from 'node:assert/strict'
import { existsSync, readFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'
import { join } from 'node:path'

const root = fileURLToPath(new URL('../../', import.meta.url))
test('Android Studio can open the Gradle project at the repository root', () => {
  for (const file of ['settings.gradle', 'build.gradle', 'gradlew', 'gradle/wrapper/gradle-wrapper.properties',
    'app/build.gradle', 'app/src/main/AndroidManifest.xml',
    'app/src/main/kotlin/ch/duartesantos/opengym/MainActivity.kt']) {
    assert.ok(existsSync(join(root, file)), file)
  }
  assert.equal(existsSync(join(root, 'frontend/android')), false)
  const config = JSON.parse(readFileSync(join(root, 'frontend/capacitor.config.json'), 'utf8'))
  assert.equal(config.android.path, '..')
  const gradle = readFileSync(join(root, 'app/build.gradle'), 'utf8')
  assert.match(gradle, /if \(variant\.flavorName in \['sideload', 'play'\]\) variant\.enable = false/)
  assert.match(gradle, /offline\s*\{\s*dimension = "channel"\s*isDefault = true/)
})
