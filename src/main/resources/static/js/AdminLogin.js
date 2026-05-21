document.querySelector('form').addEventListener('submit', async function(event) {
    event.preventDefault();

    const username = document.getElementById("username").value;
    const password = document.getElementById('password').value;

    try {
        const response = await fetch('/api/admin/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ username, password })
        });

        if (response.ok) {
            const data = await response.json();
            saveToken(data.token);
            window.location.href = data.redirectURL;
        } else {
            const data = await response.json();
            if (response.status === 404) {
                alert(data.message);
            } else if (response.status === 401) {
                alert(data.message);
            } else {
                alert('An error occurred: ' + data.message);
            }
        }
    } catch (error) {
        console.error('Error during login:', error);
        alert('An error occurred. Please try again later.');
    }
});
