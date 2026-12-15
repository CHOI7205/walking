import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import { execFileSync } from 'node:child_process';
import {fileURLToPath} from 'node:url';
import {bundledPosts} from '../server/bundled-posts.mjs';
const root=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'..');
const dist=path.join(root,'dist');
const list=dir=>fs.readdirSync(dir,{withFileTypes:true}).flatMap(e=>e.isDirectory()?list(path.join(dir,e.name)):[path.join(dir,e.name)]);
test('all 54 static pages contain one h1, unique metadata, valid JSON-LD and real internal targets',()=>{
  const pages=list(dist).filter(f=>f.endsWith('.html') && f!==path.join(dist,'app','index.html') && f!==path.join(dist,'offline.html'));
  assert.equal(pages.length,54);
  const titles=new Set(), descriptions=new Set();
  for (const file of pages) {
    const html=fs.readFileSync(file,'utf8');
    assert.equal((html.match(/<h1[ >]/g)||[]).length,1,file);
    assert.match(html,/<html lang="ko"/);
    const title=html.match(/<title>(.*?)<\/title>/s)[1];
    const description=html.match(/name="description" content="([^"]*)"/)[1];
    assert.ok(!titles.has(title),`duplicate title: ${file}`);titles.add(title);
    assert.ok(!descriptions.has(description),`duplicate description: ${file}`);descriptions.add(description);
    const graph=JSON.parse(html.match(/<script type="application\/ld\+json">(.*?)<\/script>/s)[1]);
    assert.equal(graph['@context'],'https://schema.org');
    assert.ok(graph['@graph'].some(n=>n['@type']==='Organization'));
    assert.match(html,/noindex, nofollow/,'preview must not be indexed');
    for (const match of html.matchAll(/(?:href|src)="(\/[^"?]*)[^" ]*"/g)) {
      const target=match[1].split('#')[0];
      if (target.startsWith('/api/')) continue;
      const articleSlug=target.match(/^\/press\/([a-z0-9-]+)\/$/)?.[1];
      if(articleSlug&&bundledPosts.some(post=>post.slug===articleSlug))continue;
      const local=path.join(dist,target.endsWith('/')?target+'index.html':target);
      assert.ok(fs.existsSync(local),`${file}: broken target ${target}`);
    }
    for(const match of html.matchAll(/<img\b([^>]+)>/g)) assert.match(match[1],/alt="[^"]*"/);
  }
});
test('production build requires a domain and generates canonical URL and sitemap when supplied',()=>{
  assert.throws(()=>execFileSync(process.execPath,['scripts/build.mjs','--production'],{cwd:root,stdio:'pipe',env:{...process.env,SITE_ORIGIN:'http://invalid.test'}}));
  execFileSync(process.execPath,['scripts/build.mjs','--production'],{cwd:root,stdio:'pipe',env:{...process.env,SITE_ORIGIN:'https://walk.test',BUILD_OUTPUT:'.test-dist'}});
  const output=path.join(root,'.test-dist');
  const html=fs.readFileSync(path.join(output,'index.html'),'utf8');
  assert.match(html,/<link rel="canonical" href="https:\/\/walk.test\/">/);
  assert.match(html,/index, follow, max-image-preview:large/);
  const sitemap=fs.readFileSync(path.join(output,'sitemap.xml'),'utf8');
  assert.equal((sitemap.match(/<loc>/g)||[]).length,51);
  assert.ok(sitemap.includes('<loc>https://walk.test/gallery/</loc>'));
  assert.ok(!sitemap.includes('/admin/'));
  assert.ok(!sitemap.includes('404.html'));
  assert.match(fs.readFileSync(path.join(output,'robots.txt'),'utf8'),/Sitemap: https:\/\/walk.test\/sitemap.xml/);
  const robots=fs.readFileSync(path.join(output,'robots.txt'),'utf8');
  const searchGroup=robots.split('User-agent: OAI-SearchBot\n')[1];
  assert.ok(searchGroup,'ChatGPT search must have an explicit crawler policy');
  assert.match(searchGroup,/Allow: \//);
  for (const privatePath of ['/api/', '/admin/', '/_server/']) assert.ok(searchGroup.includes('Disallow: '+privatePath));
  assert.ok(!robots.includes('User-agent: GPTBot'),'search changes must not change training preferences');
  assert.match(html,/<h1[^>]*>대한바른자세걷기협회 — 바른 자세 걷기 교육<\/h1>/);
  const faq=JSON.parse(html.match(/<script type="application\/ld\+json">(.*?)<\/script>/s)[1])['@graph'].find(n=>n['@type']==='FAQPage');
  for (const question of faq.mainEntity) {
    assert.ok(html.includes(question.name),'structured questions must also be visible');
    assert.ok(html.includes(question.acceptedAnswer.text),'structured answers must also be visible');
  }
  // Restore the report and preview output. Test output is kept separate from deployable files.
  execFileSync(process.execPath,['scripts/build.mjs'],{cwd:root,stdio:'pipe'});
});

test('hero assets get fresh URLs when their contents change so old cached controls cannot break new markup',()=>{
  const fixture=fs.mkdtempSync(path.join(root,'.test-dist','hero-cache-'));
  for(const entry of ['scripts','assets','server','content.mjs','site.config.json']) {
    fs.cpSync(path.join(root,entry),path.join(fixture,entry),{recursive:true});
  }
  const build=()=>{
    execFileSync(process.execPath,['scripts/build.mjs'],{cwd:fixture,stdio:'pipe',env:{...process.env,BUILD_OUTPUT:'dist',SITE_ORIGIN:''}});
    const html=fs.readFileSync(path.join(fixture,'dist','index.html'),'utf8');
    const script=html.match(/src="(\/assets\/hero-motion\.[a-f0-9]{12}\.js)"/)[1];
    const css=html.match(/href="(\/assets\/hero\.[a-f0-9]{12}\.css)"/)[1];
    assert.equal(fs.readFileSync(path.join(fixture,'dist',script),'utf8'),fs.readFileSync(path.join(fixture,'assets','hero-motion.js'),'utf8'));
    assert.equal(fs.readFileSync(path.join(fixture,'dist',css),'utf8'),fs.readFileSync(path.join(fixture,'assets','hero.css'),'utf8'));
    assert.doesNotMatch(html,/<button[^>]*data-motion|data-motion-time/);
    return {script,css};
  };
  const before=build();
  fs.appendFileSync(path.join(fixture,'assets','hero-motion.js'),'\n// Cache regression fixture\n');
  fs.appendFileSync(path.join(fixture,'assets','hero.css'),'\n/* Cache regression fixture */\n');
  const after=build();
  assert.notEqual(after.script,before.script);
  assert.notEqual(after.css,before.css);
});
