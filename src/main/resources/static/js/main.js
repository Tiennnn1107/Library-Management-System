const API_URL = "/api/books";
const CATEGORY_API = "/api/categories";
const BORROW_API = "/api/borrows";

let editModal;
let currentUserRole = "ROLE_USER";

document.addEventListener("DOMContentLoaded", () => {
    fetch("/api/user/me")
        .then(res => res.json())
        .then(user => {
            currentUserRole = user.role?.name || "ROLE_USER";

            // ✅ Ẩn các nút chỉ dành cho Admin nếu là User
            if (currentUserRole !== "ROLE_ADMIN") {
                document.querySelectorAll(".admin-only").forEach(el => el.style.display = "none");
            }

            loadBooks();
            loadCategories();
        });

    const modalElement = document.getElementById('editBookModal');
    if (modalElement) editModal = new bootstrap.Modal(modalElement);

    document.getElementById("addCategoryForm")?.addEventListener("submit", function(e) {
        e.preventDefault();
        fetch(CATEGORY_API, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ name: document.getElementById("categoryNameInput").value })
        }).then(res => {
            if(res.ok) {
                alert("Thêm thể loại thành công!");
                bootstrap.Modal.getInstance(document.getElementById('addCategoryModal'))?.hide();
                this.reset();
                loadCategories();
            } else {
                alert("Lỗi: Không thể thêm thể loại.");
            }
        });
    });

    document.getElementById("addBookForm")?.addEventListener("submit", function(e) {
        e.preventDefault();
        const bookData = {
            title: document.getElementById("title").value.trim(),
            author: document.getElementById("author").value.trim(),
            isbn: document.getElementById("isbn").value.trim(),
            quantity: parseInt(document.getElementById("quantity").value) || 0,
            categoryId: document.getElementById("categorySelect").value || null
        };
        fetch(API_URL, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(bookData)
        }).then(res => {
            if(res.ok) {
                alert("Thêm sách thành công!");
                bootstrap.Modal.getInstance(document.getElementById('addBookModal'))?.hide();
                this.reset();
                loadBooks();
            } else {
                alert("Lỗi: Vui lòng kiểm tra lại dữ liệu.");
            }
        });
    });

    document.getElementById("editBookForm")?.addEventListener("submit", function(e) {
        e.preventDefault();
        const id = document.getElementById("editBookId").value;
        const updateData = {
            id: parseInt(id),
            title: document.getElementById("editTitle").value.trim(),
            author: document.getElementById("editAuthor").value.trim(),
            isbn: document.getElementById("editIsbn")?.value.trim() || "",
            quantity: parseInt(document.getElementById("editQuantity").value) || 0,
            categoryId: document.getElementById("editCategorySelect").value
                ? parseInt(document.getElementById("editCategorySelect").value) : null
        };
        fetch(`${API_URL}/${id}`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(updateData)
        }).then(async res => {
            if(res.ok) {
                alert("Cập nhật thành công!");
                if(editModal) editModal.hide();
                loadBooks();
            } else {
                alert("Lỗi Server: " + await res.text());
            }
        });
    });
});

function loadBooks() {
    const tableBody = document.getElementById("bookTableBody");
    if (!tableBody) return;

    fetch(API_URL)
        .then(res => res.json())
        .then(data => {
            let html = "";
            if (!data || data.length === 0) {
                html = `<tr><td colspan="7" class="text-center text-muted">Thư viện trống.</td></tr>`;
            } else {
                data.forEach(book => {
                    // ✅ Nút Sửa/Xóa chỉ render nếu là ADMIN
                    const adminButtons = currentUserRole === "ROLE_ADMIN" ? `
                        <button class="btn btn-sm btn-warning me-1" onclick="openEditModal(${book.id})">
                            <i class="fas fa-edit"></i> Sửa
                        </button>
                        <button class="btn btn-sm btn-danger" onclick="deleteBook(${book.id})">
                            <i class="fas fa-trash"></i> Xóa
                        </button>` : `<span class="text-muted">—</span>`;

                    html += `
                        <tr>
                            <td>${book.id}</td>
                            <td class="fw-bold">${book.title}</td>
                            <td>${book.author || '---'}</td>
                            <td><code>${book.isbn || 'N/A'}</code></td>
                            <td>${book.quantity}</td>
                            <td>
                                <span class="badge ${book.categoryName ? 'bg-info text-dark' : 'bg-secondary'}">
                                    ${book.categoryName || 'Chưa phân loại'}
                                </span>
                            </td>
                            <td class="text-center">${adminButtons}</td>
                        </tr>`;
                });
            }
            tableBody.innerHTML = html;
        });
}

function openEditModal(id) {
    fetch(`${API_URL}/${id}`)
        .then(res => { if(!res.ok) throw new Error("Mã lỗi " + res.status); return res.json(); })
        .then(book => {
            document.getElementById("editBookId").value = book.id;
            document.getElementById("editTitle").value = book.title;
            document.getElementById("editAuthor").value = book.author;
            document.getElementById("editQuantity").value = book.quantity;
            if(document.getElementById("editIsbn")) document.getElementById("editIsbn").value = book.isbn || "";
            if(document.getElementById("editCategorySelect")) document.getElementById("editCategorySelect").value = book.categoryId || "";
            if(editModal) editModal.show();
        })
        .catch(err => alert("Lỗi: " + err.message));
}

function deleteBook(id) {
    if(confirm("Bạn có chắc chắn muốn xóa cuốn sách này không?")) {
        fetch(`${API_URL}/${id}`, { method: 'DELETE' })
            .then(async res => {
                if(res.ok) { alert("Đã xóa thành công!"); loadBooks(); }
                else { alert("Lỗi: " + await res.text()); }
            });
    }
}

function loadCategories() {
    fetch(CATEGORY_API)
        .then(res => res.json())
        .then(data => {
            ["categorySelect", "editCategorySelect"].forEach(id => {
                const select = document.getElementById(id);
                if (select) {
                    let html = '<option value="">-- Chọn thể loại --</option>';
                    data.forEach(cat => { html += `<option value="${cat.id}">${cat.name}</option>`; });
                    select.innerHTML = html;
                }
            });
        });
}