// Ensure this script is linked at the BOTTOM of index.html
const myForm = document.getElementById('apiForm'); 

myForm.addEventListener('submit', function(event) {
    // 1. STOP the default browser submission (stops the '?' in URL)
    event.preventDefault(); 

    // 2. Collect data
    const formData = new FormData(myForm);
    const payload = Object.fromEntries(formData.entries());

    console.log("Sending to API...", payload);

    // 3. Send to your REST endpoint
    fetch('api/submit', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
    })
    .then(res => res.json())
    .then(data => {
        console.log("API Success:", data);
        alert("Server says: " + data.message);
    })
    .catch(err => console.error("API Error:", err));
});
