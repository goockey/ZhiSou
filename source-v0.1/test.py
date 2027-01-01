from playwright.sync_api import sync_playwright
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path='/tmp/chromium',args=['--no-sandbox'])
 p=b.new_page(viewport={'width':390,'height':800})
 js=open('src/assets/focus.js').read()
 def check(url,html):
  p.route(url,lambda r:r.fulfill(content_type='text/html',body=html))
  p.goto(url)
  p.evaluate(js)
 check('https://search.bilibili.com/video?keyword=a','<section class="bili-video-card"><h3>test</h3><a href="/video/BV123"></a><a href="/video/BV123"></a></section>')
 assert p.locator('#focusList>a').count()==1
 assert 'page=2' in p.locator('nav a').get_attribute('href')
 check('https://www.bilibili.com/video/BV123/','<div><main id="playerWrap"><div id="bilibili-player">player</div></main><aside>related</aside></div>')
 p.wait_for_timeout(450)
 assert p.locator('aside').is_hidden() and p.locator('#bilibili-player').is_visible()
 print('OK')
