<%@ page contentType="text/html;charset=UTF-8" %>
<!doctype html><html lang="vi"><meta charset="utf-8"><title>Demo MVC và hàng đợi</title>
<h1>Demo request xử lý lâu</h1>
<p>Tài khoản học tập: alice/demo hoặc bob/demo. Kết quả chỉ nằm trong RAM.</p>
<form action="login" method="post"><input name="user" placeholder="alice hoặc bob" required><input name="password" type="password" placeholder="demo" required><button>Đăng nhập</button></form>
<form id="job"><input name="input" placeholder="Nội dung cần xử lý" maxlength="4096" required><button>Gửi công việc</button></form>
<pre id="result" aria-live="polite"></pre>
<script>
const result = document.getElementById('result');
document.getElementById('job').addEventListener('submit', async event => {
  event.preventDefault();
  const button = event.target.querySelector('button'); button.disabled = true;
  try {
    const response = await fetch('jobs', {method:'POST', body:new URLSearchParams(new FormData(event.target))});
    if (response.status !== 202) throw new Error('HTTP ' + response.status);
    const id = await response.text();
    for (let i = 0; i < 60; i++) {
      const status = await fetch('jobs?id=' + encodeURIComponent(id));
      if (!status.ok) throw new Error('HTTP ' + status.status);
      const text = await status.text(); result.textContent = text;
      if (text.startsWith('DONE') || text.startsWith('FAILED')) return;
      await new Promise(resolve => setTimeout(resolve, 500));
    }
    result.textContent = 'Dừng kiểm tra sau 30 giây; công việc có thể vẫn chạy.';
  } catch (error) { result.textContent = error.message; }
  finally { button.disabled = false; }
});
</script></html>
