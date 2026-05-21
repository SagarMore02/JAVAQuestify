document.addEventListener('DOMContentLoaded', () => {
     const form = document.getElementById('loginForm');
     if (!form) {
         console.error('Form element not found.');
         return;
     }

     form.addEventListener('submit', async (event) => {
         console.log('Form submit event triggered');
         event.preventDefault();

         const username = document.getElementById("Username").value;
         const password = document.getElementById("Password").value;

         const formData = {
             username: username,
             password: password,
         };

         try {
             const response = await fetch('/login-packet', {
                 method: 'POST',
                 headers: {
                     'Content-Type': 'application/json'
                 },
                 body: JSON.stringify(formData)
             });

             const data = await response.json();

             if (response.ok) {
                 saveToken(data.token);
                 window.top.location.href = data.redirectURL;
             } else {
                 alert('Login failed: ' + data.message);
             }
         } catch (error) {
             console.error('Error:', error);
             alert('Error submitting the form.');
         }
     });

     const anchor = document.getElementById('myanchor');
     if (!anchor) {
         console.error('Anchor element not found.');
         return;
     }

     anchor.addEventListener('click', async (event) => {
         event.preventDefault();
         window.location.href = '/t';
     });

     const forgotLink = document.getElementById("forgot-id");
     const popup = document.getElementById("sagar-class");
     const closePopup = document.getElementById("closePopup");

     const resetPopup = document.createElement("div");
     resetPopup.id = "reset-popup";
     resetPopup.className = "sagar-class";
     resetPopup.style.display = "none";
     resetPopup.innerHTML = `
         <div class="popup-content">
             <span id="closeResetPopup" class="close-btn">&times;</span>
             <h2>Reset Password</h2>
             <form id="reset-password-form">
                 <label for="token">Otp Received in mail</label><br>
                 <input type="text" id="token" name="token" required>
                 <br>
                 <label for="new-password">New Password</label><br>
                 <input type="password" id="new-password" name="new-password" required>
                 <br>
                 <label for="confirm-password">Confirm Password</label><br>
                 <input type="password" id="confirm-password" name="confirm-password" required>
                 <br>
                 <button type="submit">Reset Password</button>
             </form>
             <p id="reset-message"></p>
         </div>
     `;
     document.body.appendChild(resetPopup);

     document.getElementById('closeResetPopup').onclick = function (event){
         resetPopup.style.display = "none";
     }

     forgotLink.onclick = function (event) {
         event.preventDefault();
         popup.style.display = "flex";
     };

     closePopup.onclick = function () {
         popup.style.display = "none";
         resetPopup.style.display = "none";
     };

     window.onclick = function (event) {
         if (event.target === popup) {
             popup.style.display = "none";
             resetPopup.style.display = "none";
         }
     };

     const resetform = document.getElementById('forgot-password-form');
     resetform.addEventListener('submit', async (event) => {
         event.preventDefault();

         const email = document.getElementById('email').value;

         try {
             const response = await fetch('/forgot-password', {
                 method: 'POST',
                 headers: { 'Content-Type': 'application/json' },
                 body: JSON.stringify({ email })
             });

             const result = await response.json();
             document.getElementById('message').textContent = result.message;

             if (response.ok) {
                 popup.style.display = "none";
                 resetPopup.style.display = "flex";
                 document.getElementById("email").value = email;
             } else {
                 document.getElementById("message").textContent = `Error: ${result.message}`;
             }
         } catch (error) {
             document.getElementById('message').textContent = `Error: ${error.message}`;
             console.error('Error:', error);
         }
     });

     const resetForm = document.getElementById("reset-password-form");
     resetForm.addEventListener("submit", async (event) => {
         event.preventDefault();

         const email = document.getElementById("email").value;
         const token = document.getElementById("token").value;
         const newPassword = document.getElementById("new-password").value;
         const confirmPassword = document.getElementById("confirm-password").value;

         if (newPassword !== confirmPassword) {
             document.getElementById("reset-message").textContent = "Passwords do not match.";
             return;
         }

         try {
             const response = await fetch("/reset-password", {
                 method: "POST",
                 headers: { "Content-Type": "application/json" },
                 body: JSON.stringify({ email, token, newPassword }),
             });

             const result = await response.json();

             if (response.ok) {
                 document.getElementById("reset-message").textContent = result.message;
                 window.location.href = "/login.html";
             } else {
                 document.getElementById("reset-message").textContent = `Error: ${result.message}`;
             }
         } catch (error) {
             document.getElementById("reset-message").textContent = `Error: ${error.message}`;
             console.error("Error:", error);
         }
     });

 });
