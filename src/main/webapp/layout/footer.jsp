<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!-- ===================================================================== -->
<!-- THANH FOOTER CỐ ĐỊNH (FOOTER: THÔNG TIN KHÁCH SẠN THE ROYAL HOTEL)     -->
<!-- ===================================================================== -->
<footer style="background: #ffffff; border-top: 1px solid #e5ebe7; padding: 16px 28px; margin-top: auto; display: flex; justify-content: space-between; align-items: center; font-size: 12px; color: #6b7a70; flex-wrap: wrap; gap: 10px;">
    <div>
        <b>© 2026 THE ROYAL HOTEL MANAGEMENT SYSTEM.</b> Bảo lưu mọi quyền.
    </div>
    <div style="display: flex; align-items: center; gap: 16px;">
        <span><i class='bx bx-buildings'></i> 2 Tòa Nhà: Clarence &amp; Windsor (300 Phòng)</span>
        <span>•</span>
        <span><i class='bx bx-phone-call'></i> Hotline CSKH: 1900-ROYAL (24/7)</span>
        <span>•</span>
        <span style="color: #557c56; font-weight: 600;">Chuẩn Phong Cách Hoàng Gia &amp; Hiện Đại</span>
    </div>
</footer>

<style>
    .royal-table-pagination { display:flex; justify-content:flex-end; align-items:center; gap:7px; flex-wrap:wrap; padding:12px 4px; color:#536273; font-size:12px; }
    .royal-table-pagination select,.royal-table-pagination button { border:1px solid #d7dee7; border-radius:4px; background:#fff; color:#344054; padding:5px 8px; font:inherit; }
    .royal-table-pagination button { cursor:pointer; min-width:28px; }
    .royal-table-pagination button:disabled { opacity:.45; cursor:default; }
    .royal-table-pagination button.is-current { background:#557c56; border-color:#557c56; color:#fff; }
    .royal-table-pagination .royal-page-gap { padding:0 3px; }
</style>
<script>
    (function () {
        document.querySelectorAll('table tbody').forEach(function (tbody, index) {
            if (tbody.dataset.noPagination === 'true' || tbody.dataset.paginationReady === 'true') return;
            var rows = Array.from(tbody.querySelectorAll(':scope > tr'));
            if (rows.length <= 10) return;
            tbody.dataset.paginationReady = 'true';
            var pageSize = 10;
            var page = 1;
            var pages = Math.ceil(rows.length / pageSize);
            var nav = document.createElement('nav');
            nav.className = 'royal-table-pagination';
            nav.setAttribute('aria-label', 'Phân trang danh sách');
            nav.innerHTML = '<span>Xem</span><select aria-label="Số dòng mỗi trang"><option value="10">10</option><option value="50">50</option><option value="100">100</option></select><span>mục</span><button type="button" data-page="prev">Trước</button><span class="royal-page-buttons"></span><button type="button" data-page="next">Tiếp</button>';
            var table = tbody.closest('table');
            table.insertAdjacentElement('afterend', nav);
            var select = nav.querySelector('select');
            var pageButtons = nav.querySelector('.royal-page-buttons');
            function paint() {
                pageSize = Number(select.value);
                pages = Math.max(1, Math.ceil(rows.length / pageSize));
                page = Math.min(page, pages);
                rows.forEach(function (row, rowIndex) {
                    row.hidden = rowIndex < (page - 1) * pageSize || rowIndex >= page * pageSize;
                });
                nav.querySelector('[data-page="prev"]').disabled = page <= 1;
                nav.querySelector('[data-page="next"]').disabled = page >= pages;
                var first = Math.max(1, Math.min(page - 2, pages - 4));
                var last = Math.min(pages, first + 4);
                var html = '';
                if (first > 1) html += '<span class="royal-page-gap">…</span>';
                for (var p = first; p <= last; p++) html += '<button type="button" data-number="' + p + '" class="' + (p === page ? 'is-current' : '') + '" aria-current="' + (p === page ? 'page' : 'false') + '">' + p + '</button>';
                if (last < pages) html += '<span class="royal-page-gap">…</span>';
                pageButtons.innerHTML = html;
            }
            select.addEventListener('change', function () { page = 1; paint(); });
            nav.addEventListener('click', function (event) {
                var target = event.target.closest('button');
                if (!target || target.disabled) return;
                if (target.dataset.page === 'prev') page--;
                else if (target.dataset.page === 'next') page++;
                else if (target.dataset.number) page = Number(target.dataset.number);
                paint();
            });
            paint();
        });
    })();
</script>
