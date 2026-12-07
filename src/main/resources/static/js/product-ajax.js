const ProductAjax = (() => {
    const PROD_API = '/api/v1/products';
    const CAT_API = '/api/v1/categories';
    let modalInstance;

    function resolveMedia(path) {
        if (!path) return 'https://via.placeholder.com/52?text=SP';
        if (path.startsWith('http://') || path.startsWith('https://')) return path;
        return '/media/' + path;
    }

    function safeText(str) {
        return $('<div>').text(str ?? '').html();
    }

    function formatPrice(val) {
        return Number(val || 0).toLocaleString('vi-VN') + ' đ';
    }

    function notify(msg, isError = false) {
        const toastEl = document.getElementById('statusToast');
        $('#toastMessage').text(msg);
        toastEl.className = 'toast align-items-center text-white border-0 ' + (isError ? 'bg-danger' : 'bg-success');
        bootstrap.Toast.getOrCreateInstance(toastEl, { delay: 3000 }).show();
    }

    function loadCategories() {
        return $.ajax({
            url: CAT_API,
            method: 'GET',
            dataType: 'json',
            success: (res) => {
                const cats = res.data || [];
                const opts = cats.map(c => `<option value="${c.id}">${safeText(c.name)}</option>`).join('');
                $('#prodCategoryId').html(opts);
                const selectedFilter = $('#filterCategoryId').val();
                $('#filterCategoryId').html('<option value="">Tất cả danh mục</option>' + opts).val(selectedFilter);
            }
        });
    }

    function fetchList() {
        const params = new URLSearchParams();
        const kw = $('#keywordInput').val().trim();
        const catId = $('#filterCategoryId').val();
        if (kw) params.append('keyword', kw);
        if (catId) params.append('categoryId', catId);

        const qs = params.toString() ? '?' + params.toString() : '';
        $.ajax({
            url: PROD_API + qs,
            method: 'GET',
            dataType: 'json',
            success: (res) => renderRows(res.data || []),
            error: () => notify('Không thể tải danh sách sản phẩm!', true)
        });
    }

    function renderRows(items) {
        const tbody = $('#prodTableBody');
        tbody.empty();
        $('#totalCountBadge').text(items.length + ' sản phẩm');

        if (items.length === 0) {
            tbody.append('<tr><td colspan="8" class="text-center py-4 text-muted">Không có sản phẩm nào phù hợp.</td></tr>');
            return;
        }

        items.forEach(p => {
            const tr = $('<tr>');
            tr.append(`<td><span class="badge text-bg-dark">#${p.id}</span></td>`);
            tr.append(`<td><img src="${safeText(resolveMedia(p.imagePath))}" class="media-thumb" alt="sp" onerror="this.src='https://via.placeholder.com/52?text=SP'"></td>`);
            tr.append(`<td><div class="fw-semibold">${safeText(p.name)}</div><div class="small text-muted text-truncate" style="max-width: 260px;">${safeText(p.description)}</div></td>`);
            tr.append(`<td><span class="badge bg-info-subtle text-info-emphasis border">${safeText(p.categoryName || '—')}</span></td>`);
            tr.append(`<td class="text-end fw-bold text-danger">${formatPrice(p.price)}</td>`);
            tr.append(`<td class="text-center">${p.quantity} <small class="text-muted">(-${p.discount}%)</small></td>`);
            tr.append(`<td class="text-center">${p.active
                ? '<span class="badge text-bg-success">Đang bán</span>'
                : '<span class="badge text-bg-secondary">Tạm ẩn</span>'}</td>`);

            const tdAct = $('<td class="text-end">');
            const btnEdit = $('<button class="btn btn-sm btn-outline-primary me-1"><i class="bi bi-pencil-square"></i> Sửa</button>');
            btnEdit.on('click', () => openEdit(p));
            const btnDel = $('<button class="btn btn-sm btn-outline-danger"><i class="bi bi-trash3"></i> Xóa</button>');
            btnDel.on('click', () => removeItem(p.id, p.name));
            tdAct.append(btnEdit, btnDel);
            tr.append(tdAct);
            tbody.append(tr);
        });
    }

    function openCreate() {
        $('#productForm')[0].reset();
        $('#prodId').val('');
        $('#prodActive').val('true');
        $('#imgPreview').addClass('d-none').attr('src', '');
        $('#prodModalLabel').text('Thêm Sản Phẩm Mới');
        loadCategories().then(() => modalInstance.show());
    }

    function openEdit(p) {
        $('#productForm')[0].reset();
        loadCategories().then(() => {
            $('#prodId').val(p.id);
            $('#prodName').val(p.name);
            $('#prodPrice').val(p.price);
            $('#prodQuantity').val(p.quantity);
            $('#prodDiscount').val(p.discount);
            $('#prodActive').val(String(p.active));
            $('#prodCategoryId').val(p.categoryId);
            $('#prodDescription').val(p.description || '');
            if (p.imagePath) {
                $('#imgPreview').removeClass('d-none').attr('src', resolveMedia(p.imagePath));
            } else {
                $('#imgPreview').addClass('d-none');
            }
            $('#prodModalLabel').text('Chỉnh Sửa Sản Phẩm #' + p.id);
            modalInstance.show();
        });
    }

    function submitForm(e) {
        e.preventDefault();
        const id = $('#prodId').val();
        const formData = new FormData();
        formData.append('name', $('#prodName').val().trim());
        formData.append('price', $('#prodPrice').val());
        formData.append('quantity', $('#prodQuantity').val());
        formData.append('discount', $('#prodDiscount').val() || '0');
        formData.append('active', $('#prodActive').val());
        formData.append('categoryId', $('#prodCategoryId').val());
        formData.append('description', $('#prodDescription').val().trim());

        const fileInput = document.getElementById('prodImageFile');
        if (fileInput.files.length > 0) {
            formData.append('imageFile', fileInput.files[0]);
        }

        const isEdit = Boolean(id);
        $.ajax({
            url: isEdit ? `${PROD_API}/${id}` : PROD_API,
            method: isEdit ? 'PUT' : 'POST',
            data: formData,
            processData: false,
            contentType: false,
            success: (res) => {
                modalInstance.hide();
                notify(res.message || 'Lưu sản phẩm thành công!');
                fetchList();
            },
            error: (xhr) => notify(xhr.responseJSON?.message || 'Lưu sản phẩm thất bại!', true)
        });
    }

    function removeItem(id, name) {
        if (!confirm(`Xác nhận xóa sản phẩm "${name}"?`)) return;
        $.ajax({
            url: `${PROD_API}/${id}`,
            method: 'DELETE',
            success: (res) => {
                notify(res.message || 'Đã xóa sản phẩm!');
                fetchList();
            },
            error: (xhr) => notify(xhr.responseJSON?.message || 'Xóa thất bại!', true)
        });
    }

    function init() {
        modalInstance = new bootstrap.Modal(document.getElementById('productModal'));
        $('#btnOpenCreate').on('click', openCreate);
        $('#productForm').on('submit', submitForm);
        $('#searchBarForm').on('submit', (e) => {
            e.preventDefault();
            fetchList();
        });
        $('#filterCategoryId').on('change', fetchList);
        $('#btnResetSearch').on('click', () => {
            $('#keywordInput').val('');
            $('#filterCategoryId').val('');
            fetchList();
        });
        $('#prodImageFile').on('change', function () {
            if (this.files && this.files[0]) {
                $('#imgPreview').removeClass('d-none').attr('src', URL.createObjectURL(this.files[0]));
            }
        });
        loadCategories().then(fetchList);
    }

    return { init };
})();

$(document).ready(() => ProductAjax.init());
