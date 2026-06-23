const API = 'http://localhost:8080/api';

// ─── AUTH ───────────────────────────────

async function login() {

    const email = document.getElementById('loginEmail').value;
    const password = document.getElementById('loginPassword').value;

    const res = await fetch(`${API}/auth/login`, {
        method: 'POST',
        headers: {'Content-Type':'application/json'},
        body: JSON.stringify({ email, password })
    });

    if (res.ok) {

        const user = await res.json();

        localStorage.setItem('user',
            JSON.stringify(user));

        window.location.href = 'dashboard.html';

    } else {

        document.getElementById('loginError')
            .textContent = 'Invalid credentials!';
    }
}


// ─── REGISTER ───────────────────────────

async function register() {

    const name = document.getElementById('regName').value;
    const email = document.getElementById('regEmail').value;
    const password = document.getElementById('regPassword').value;

    const res = await fetch(`${API}/auth/register`, {

        method: 'POST',
        headers: {'Content-Type':'application/json'},
        body: JSON.stringify({name, email, password})

    });

    if (res.ok) {

        alert('Registered! Please login.');

        showLogin();

    } else {

        document.getElementById('regError')
            .textContent = 'Registration failed!';
    }
}


function logout() {

    localStorage.removeItem('user');

    window.location.href = 'index.html';
}


function showRegister() {

    document.getElementById('loginForm').style.display = 'none';
    document.getElementById('registerForm').style.display = 'block';
}


function showLogin() {

    document.getElementById('registerForm').style.display = 'none';
    document.getElementById('loginForm').style.display = 'block';
}


// ─── LOAD FILES ─────────────────────────

async function loadFiles() {

    const user = JSON.parse(localStorage.getItem('user'));

    if (!user) {
        window.location.href = 'index.html';
        return;
    }

    document.getElementById('navUserName').textContent = user.name;

    const res = await fetch(`${API}/files/list/${user.id}`);
    const files = await res.json();

    document.getElementById('totalFiles').textContent = files.length;

    const list = document.getElementById('fileList');
    list.innerHTML = '';

    if (files.length === 0) {

        list.innerHTML = `
        <tr>
            <td colspan="4" class="text-center text-muted">
            No files yet. Upload one!
            </td>
        </tr>`;

        return;
    }

    files.forEach(file => {

        list.innerHTML += `
        <tr>

        <td>
            ${getFileIcon(file.originalName)}
            ${file.originalName}
        </td>

        <td>
            ${formatSize(file.fileSize)}
        </td>

        <td>
            <span class="badge bg-success">
            Encrypted
            </span>
        </td>

        <td>

            <button class="btn btn-sm btn-outline-primary me-1"
            onclick="previewFile(${file.id},
            '${file.originalName}')">

            <i class="bi bi-eye"></i>

            </button>

            <a href="${API}/files/download/${file.id}"
            class="btn btn-sm btn-outline-success me-1">

            <i class="bi bi-download"></i>

            </a>

            <button class="btn btn-sm btn-outline-info me-1"
            onclick="goShare(${file.id},
            '${file.originalName}')">

            <i class="bi bi-share"></i>

            </button>

            <button class="btn btn-sm btn-outline-danger"
            onclick="deleteFile(${file.id})">

            <i class="bi bi-trash"></i>

            </button>

        </td>

        </tr>
        `;
    });

    updateStorage(files);
}


// ─── FILE ICONS ─────────────────────────

function getFileIcon(name){

name = name.toLowerCase();   // IMPORTANT

// VIDEO

if(name.endsWith(".mp4") ||
   name.endsWith(".mov") ||
   name.endsWith(".mkv") ||
   name.endsWith(".avi"))
return '<i class="bi bi-file-earmark-play text-warning me-1"></i>';


// PDF

if(name.endsWith(".pdf"))
return '<i class="bi bi-file-earmark-pdf text-danger me-1"></i>';


// EXCEL

if(name.endsWith(".xlsx") ||
   name.endsWith(".xls"))
return '<i class="bi bi-file-earmark-excel text-success me-1"></i>';


// IMAGE

if(name.endsWith(".png") ||
   name.endsWith(".jpg") ||
   name.endsWith(".jpeg"))
return '<i class="bi bi-file-earmark-image text-success me-1"></i>';


// DEFAULT

return '<i class="bi bi-file-earmark text-secondary me-1"></i>';
}


// ─── FILE PREVIEW ───────────────────────

function previewFile(id,name){

const modal = new bootstrap.Modal(
document.getElementById("previewModal"));

const img = document.getElementById("previewImage");
const pdf = document.getElementById("previewPdf");
const video = document.getElementById("previewVideo");
const excel = document.getElementById("previewExcel");

img.style.display="none";
pdf.style.display="none";
video.style.display="none";
excel.style.display="none";

const url = `/api/files/download/${id}`;

name = name.toLowerCase();

if(name.endsWith(".png") ||
name.endsWith(".jpg") ||
name.endsWith(".jpeg")){

img.src=url;
img.style.display="block";

}

else if(name.endsWith(".pdf")){

pdf.src=url;
pdf.style.display="block";

}

else if(name.endsWith(".mp4") ||
name.endsWith(".mov") ||
name.endsWith(".mkv")){

video.src=url;
video.style.display="block";

}

else if(name.endsWith(".xlsx") ||
name.endsWith(".xls")){

excel.src="https://view.officeapps.live.com/op/embed.aspx?src=" +
window.location.origin + url;

excel.style.display="block";

}

modal.show();
}


// ─── FILE SIZE ──────────────────────────

function formatSize(bytes) {

if (bytes < 1024) return bytes + ' B';

if (bytes < 1048576)
return (bytes/1024).toFixed(1) + ' KB';

return (bytes/1048576).toFixed(1) + ' MB';

}


// ─── DELETE FILE ────────────────────────

async function deleteFile(fileId) {

const confirmDelete = confirm(
"Are you sure you want to delete this file?");

if (!confirmDelete) return;

const res = await fetch(
`${API}/files/delete/${fileId}`, {
method: 'DELETE'
});

if (res.ok) {

alert("File deleted successfully");

loadFiles();

} else {

alert("Delete failed!");
}

}


// ─── UPLOAD FILE ────────────────────────

async function uploadFile() {

const user = JSON.parse(localStorage.getItem('user'));
const file = document.getElementById('fileInput').files[0];

if (!file) {

alert("Please select a file");
return;

}

const formData = new FormData();

formData.append("file", file);
formData.append("userId", user.id);

const res = await fetch(`${API}/files/upload`, {

method: 'POST',
body: formData

});

if (res.ok) {

alert("File uploaded successfully");

window.location.href = "dashboard.html";

} else {

alert("Upload failed!");

}

}


// ─── SHARE ──────────────────────────────

function goShare(fileId, fileName) {

localStorage.setItem('shareFileId', fileId);
localStorage.setItem('shareFileName', fileName);

window.location.href = 'share.html';

}


function loadSharePage() {

const fileName = localStorage.getItem('shareFileName');

document.getElementById('shareFileName')
.textContent = fileName || 'No file';

}


async function shareFile() {

const fileId = localStorage.getItem('shareFileId');
const email = document.getElementById('shareEmail').value;

if (!email) {

alert('Enter email!');
return;

}

const res = await fetch(
`${API}/files/share/${fileId}?email=${email}`,
{ method: 'POST' });

const status = document.getElementById('shareStatus');

if (res.ok) {

status.textContent = '✅ File shared!';

setTimeout(() => {

window.location.href = 'dashboard.html';

},1500);

} else {

status.textContent = '❌ Share failed!';
}

}

//local cloud status

async function loadCloudStatus(){

const res = await fetch(`${API}/files/cloud-status`);

const data = await res.json();

document.getElementById("cloud1Status").innerText =
"Cloud1 : " + data.cloud1;

document.getElementById("cloud2Status").innerText =
"Cloud2 : " + data.cloud2;

document.getElementById("cloud3Status").innerText =
"Cloud3 : " + data.cloud3;

}


// ─── PAGE INIT ───────────────────────────

const page = window.location.pathname;

if (page.includes('dashboard')) loadFiles();
if (page.includes('share')) loadSharePage();