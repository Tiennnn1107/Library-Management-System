const BORROW_API = "http://localhost:8080/api/borrows";
let currentUser = null;

document.addEventListener("DOMContentLoaded", () => {
    loadCurrentUser();

    document.getElementById("borrowForm")?.addEventListener("submit", function(e) {
        e.preventDefault();
        const borrowData = {
            userId: document.getElementById("userIdHidden").value,
            bookId: document.getElementById("bookId").value,
            dueDate: document.getElementById("dueDate").value
        };
        fetch(BORROW_API, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(borrowData)
        }).then(res => {
            if(res.ok) {
                alert("Tạo phiếu mượn thành công!");
                document.getElementById("bookId").value = "";
                document.getElementById("dueDate").value = "";
                loadBorrows();
            } else {
                alert("Lỗi: Kiểm tra lại ID Sách hoặc sách đã hết!");
            }
        });
    });
});

function loadCurrentUser() {
    fetch("/api/user/me")
        .then(res => { if(!res.ok) throw new Error(); return res.json(); })
        .then(user => {
            currentUser = user;
            document.getElementById("userIdHidden").value = user.id;
            document.getElementById("userDisplay").value = `${user.fullName} (ID: ${user.id})`;
            loadBorrows();
        })
        .catch(() => window.location.href = "/login.html");
}

function loadBorrows() {
    fetch(BORROW_API)
        .then(res => res.json())
        .then(data => {
            const isAdmin = currentUser?.role?.name === "ROLE_ADMIN";

            // ✅ User chỉ thấy phiếu của mình, Admin thấy tất cả
            const filtered = isAdmin
                ? data
                : data.filter(item => item.userId === currentUser.id);

            let html = "";
            if (filtered.length === 0) {
                html = `<tr><td colspan="7" class="text-center text-muted">Không có phiếu mượn nào.</td></tr>`;
            } else {
                filtered.forEach(item => {
                    const isDone = item.status === "RETURNED";
                    const badgeClass = isDone ? 'bg-success' : 'bg-warning text-dark';
                    const statusText = isDone ? 'Đã trả' : 'Đang mượn';

                    // ✅ Chỉ Admin mới thấy nút Trả sách
                    const actionBtn = isDone
                        ? '<span class="text-muted">Hoàn tất</span>'
                        : (isAdmin
                            ? `<button class="btn btn-sm btn-primary" onclick="returnBook(${item.id})">Trả sách</button>`
                            : '<span class="text-muted">—</span>');

                    html += `
                        <tr>
                            <td>${item.id}</td>
                            <td>${item.userName || 'Không xác định'}</td>
                            <td>${item.bookTitle || 'Không xác định'}</td>
                            <td>${new Date(item.borrowDate).toLocaleDateString('vi-VN')}</td>
                            <td>${new Date(item.dueDate).toLocaleDateString('vi-VN')}</td>
                            <td><span class="badge ${badgeClass}">${statusText}</span></td>
                            <td>${actionBtn}</td>
                        </tr>`;
                });
            }
            document.getElementById("borrowTableBody").innerHTML = html;
        });
}

function returnBook(id) {
    if(confirm("Xác nhận trả sách?")) {
        fetch(`${BORROW_API}/${id}/return`, { method: 'PUT' })
            .then(res => {
                if(res.ok) { alert("Đã trả sách thành công!"); loadBorrows(); }
                else { alert("Lỗi khi trả sách!"); }
            });
    }
}