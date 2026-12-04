import test from 'node:test';
import assert from 'node:assert/strict';
import {renderMarkdown} from '../server/render-press.mjs';
import {bundledPosts} from '../server/bundled-posts.mjs';

test('patient guide renders comparison tables and ordered exercise steps safely',()=>{
  const post=bundledPosts.find(p=>p.slug==='plantar-fasciitis-causes-treatment-exercise-guide');
  const html=renderMarkdown(post.body);
  assert.equal((html.match(/<table>/g)||[]).length,6);
  assert.ok(html.includes('<ol>'));
  assert.ok(!html.includes('블로그 검토용 원고'));
  const malicious=renderMarkdown('| <img src=x onerror=alert(1)> | Treatment |\n| --- | --- |\n| **Value** | <script>alert(1)</script> |');
  assert.ok(!malicious.includes('<img'));
  assert.ok(!malicious.includes('<script>'));
  assert.ok(malicious.includes('&lt;script&gt;'));
  assert.ok(malicious.includes('<strong>Value</strong>'));
});
