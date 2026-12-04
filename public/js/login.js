const form = document.getElementById('loginForm');
const password = document.getElementById('password');
const errorElement = document.getElementById('loginError');
const button = document.getElementById('loginButton');
document.getElementById('showPassword').addEventListener('change', event => { password.type = event.target.checked ? 'text' : 'password'; });
form.addEventListener('submit', async event => {
  event.preventDefault();
  button.disabled = true;
  button.textContent = 'Входим…';
  errorElement.textContent = '';
  try {
    await Api.post('/api/auth/login', {login:document.getElementById('login').value.trim(),password:password.value,role:document.getElementById("role").value});
    localStorage.removeItem('currentStaffId');
    location.replace('workspace.html');
  } catch (error) {
    errorElement.textContent = error.message;
    password.value = '';
    password.focus();
  } finally { button.disabled = false; button.textContent = 'Войти'; }
});

document.getElementById('registerButton').onclick=async()=>{const name=prompt('Ваше имя');if(!name)return;try{await Api.post('/api/auth/register',{name,login:document.getElementById('login').value.trim(),password:password.value});document.getElementById('role').value='client';form.requestSubmit();}catch(e){errorElement.textContent=e.message;}};
