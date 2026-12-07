const CategoryAjax = (() => {
    const API_URL = '/api/v1/categories';
    let modalInstance;

    function resolveMedia(path) {
        if (!path) return 'https://via.placeholder.com/52?text=Cat';
        if (path.startsWith('http://') || path.startsWith('https://')) return path;
        return '/media/' + path;
    }

    function safeText(str) {
        return $('<div>').text(str ?? '').html();
    }

    function notify(msg, isError = false) {
        const toastEl = document.getElementById('statusToast');
        $('#toastMessage').text(msg);
        toastEl.className = 'toast align-items-center text-white border-0 ' + (isError ? 'bg-danger' : 'bg-success');
        bootstrap.Toast.getOrCreateInstance(toastEl, { delay: 3000 }).show();
    }

    function fetchList(keyword = '') {
        const query = keyword ? '?keyword=' + encodeURIComponent(keyword) : '';
        $.ajax({
            url: API_URL + query,
            method: 'GET',
            dataType: 'json',
            success: (res) => renderRows(res.data || []),
            error: () => notify('Không thể tải danh sách danh mục!', true)
        });
    }

    function renderRows(items) {
        const tbody = $('#catTableBody');
        tbody.empty();
        $('#totalCountBadge').text(items.length + ' danh mục');

        if (items.length === 0) {
            tbody.append('<tr><td colspan="5" class="text-center py-4 text-muted">Không có dữ liệu danh mục.</td></tr>');
            return;
        }

        items.forEach(item => {
            const tr = $('<tr>');
            tr.append(`<td><span class="badge text-bg-dark">#${item.id}</span></td>`);
            tr.append(`<td><img src="${safeText(resolveMedia(item.iconPath))}" class="media-thumb" alt="icon" onerror="this.src='https://via.placeholder.com/52?text=Cat'"></td>`);
            tr.append(`<td class="fw-semibold">${safeText(item.name)}</td>`);
            tr.append(`<td class="text-center"><span class="badge rounded-pill text-bg-light border">${item.productCount} SP</span></td>`);

            const tdAct = $('<td class="text-end">');
            const btnEdit = $('<button class="btn btn-sm btn-outline-primary me-1"><i class="bi bi-pencil-square"></i> Sửa</button>');
            btnEdit.on('click', () => openEdit(item));

            const btnDel = $('<button class="btn btn-sm btn-outline-danger"><i class="bi bi-trash3"></i> Xóa</button>');
            btnDel.on('click', () => removeItem(item.id, item.name));

            tdAct.append(btnEdit, btnDel);
            tr.append(tdAct);
            tbody.append(tr);
        });
    }

    function openCreate() {
        $('#categoryForm')[0].reset();
        $('#catId').val('');
        $('#iconPreview').addClass('d-none').attr('src', '');
        $('#catModalLabel').text('Thêm Danh Mục Mới');
        modalInstance.show();
    }

    function openEdit(item) {
        $('#categoryForm')[0].reset();
        $('#catId').val(item.id);
        $('#catName').val(item.name);
        if (item.iconPath) {
            $('#iconPreview').removeClass('d-none').attr('src', resolveMedia(item.iconPath));
        } else {
            $('#iconPreview').addClass('d-none');
        }
        $('#catModalLabel').text('Chỉnh Sửa Danh Mục #' + item.id);
        modalInstance.show();
    }

    function submitForm(e) {
        e.preventDefault();
        const id = $('#catId').val();
        const formData = new FormData();
        formData.append('name', $('#catName').val().trim());

        const fileInput = document.getElementById('catIconFile');
        if (fileInput.files.length > 0) {
            formData.append('iconFile', fileInput.files[0]);
        }

        const isEdit = Boolean(id);
        $.ajax({
            url: isEdit ? `${API_URL}/${id}` : API_URL,
            method: isEdit ? 'PUT' : 'POST',
            data: formData,
            processData: false,
            contentType: false,
            success: (res) => {
                modalInstance.hide();
                notify(res.message || 'Lưu danh mục thành công!');
                fetchList($('#keywordInput').val().trim());
            },
            error: (xhr) => {
                const errMsg = xhr.responseJSON?.message || 'Thao tác thất bại!';
                notify(errMsg, true);
            }
        });
    }

    function removeItem(id, name) {
        if (!confirm(`Xác nhận xóa danh mục "${name}"? Toàn bộ sản phẩm thuộc danh mục này cũng sẽ bị xóa.`)) {
            return;
        }
        $.ajax({
            url: `${API_URL}/${id}`,
            method: 'DELETE',
            success: (res) => {
                notify(res.message || 'Đã xóa danh mục!');
                fetchList($('#keywordInput').val().trim());
            },
            error: (xhr) => notify(xhr.responseJSON?.message || 'Xóa thất bại!', true)
        });
    }

    function init() {
        modalInstance = new bootstrap.Modal(document.getElementById('categoryModal'));
        $('#btnOpenCreate').on('click', openCreate);
        $('#categoryForm').on('submit', submitForm);
        $('#searchBarForm').on('submit', (e) => {
            e.preventDefault();
            fetchList($('#keywordInput').val().trim());
        });
        $('#btnResetSearch').on('click', () => {
            $('#keywordInput').val('');
            fetchList('');
        });
        $('#catIconFile').on('change', function () {
            if (this.files && this.files[0]) {
                $('#iconPreview').removeClass('d-none').attr('src', URL.createObjectURL(this.files[0]));
            }
        });
        fetchList();
    }

    return { init };
})();

$(document).ready(() => CategoryAjax.init());
