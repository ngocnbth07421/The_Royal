(function () {
    const text = (value) => String(value || '').replace(/[&<>"']/g, ch => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    }[ch]));

    function render(container, counts, roomId) {
        const [adults, under6, over6] = counts;
        const total = adults + under6 + over6;
        const previous = {};
        container.querySelectorAll('[data-guest-index][data-guest-field]').forEach(input => {
            previous[`${input.dataset.guestIndex}:${input.dataset.guestField}`] = input.value;
        });
        const dateMax = new Date().toISOString().slice(0, 10);
        let html = `<div class="occupants-heading"><strong>Khai báo ${total} khách lưu trú</strong><small>Thông tin này cần hoàn tất trước khi tạo đơn.</small></div><div class="occupants-grid">`;
        for (let i = 0; i < total; i++) {
            const isChild = i >= adults;
            const label = isChild ? `Trẻ em ${i - adults + 1}` : `Người lớn ${i + 1}`;
            const prefix = `khachLuuTru_${roomId}_${i}_`;
            const field = (key, caption, type, required = true, extra = '') => {
                const name = prefix + key;
                const value = previous[`${i}:${key}`] || (key === 'quocTich' ? 'Việt Nam' : '');
                return `<label class="occupant-field">${caption}<input data-guest-index="${i}" data-guest-field="${key}" type="${type}" name="${name}" value="${text(value)}" ${required ? 'required' : ''} ${extra}></label>`;
            };
            const typeName = prefix + 'loaiGiayTo';
            const savedType = previous[`${i}:loaiGiayTo`] || 'CCCD';
            const savedNumber = previous[`${i}:soGiayTo`] || '';
            html += `<fieldset class="occupant-card"><legend>${label}</legend><div class="occupant-fields">`;
            html += field('hoTen', 'Họ và tên', 'text', true, 'maxlength="150" autocomplete="off"');
            html += field('ngaySinh', 'Ngày sinh', 'date', true, `max="${dateMax}"`);
            html += field('quocTich', 'Quốc tịch', 'text', true, 'maxlength="60"');
            html += `<label class="occupant-field">Loại giấy tờ<select data-guest-index="${i}" data-guest-field="loaiGiayTo" name="${typeName}" required><option value="CCCD" ${savedType === 'CCCD' ? 'selected' : ''}>CCCD</option><option value="Hộ chiếu" ${savedType === 'Hộ chiếu' ? 'selected' : ''}>Hộ chiếu</option><option value="Khác" ${savedType === 'Khác' ? 'selected' : ''}>Khác</option><option value="Không có" ${savedType === 'Không có' ? 'selected' : ''}>Không có</option></select></label>`;
            html += `<label class="occupant-field">Số giấy tờ<input data-guest-index="${i}" data-guest-field="soGiayTo" type="text" name="${prefix}soGiayTo" value="${text(savedNumber)}" maxlength="100" ${savedType !== 'Không có' ? 'required' : ''} ${savedType === 'Không có' ? 'disabled' : ''}></label>`;
            html += '</div></fieldset>';
        }
        container.innerHTML = html + '</div>';
        container.querySelectorAll('select[name$="loaiGiayTo"]').forEach(select => select.addEventListener('change', () => {
            const id = select.name.replace('loaiGiayTo', 'soGiayTo');
            const number = container.querySelector(`[name="${CSS.escape(id)}"]`);
            const noDocument = select.value === 'Không có';
            number.disabled = noDocument;
            number.required = !noDocument;
            if (noDocument) number.value = '';
        }));
    }

    window.renderBookingOccupants = (container, counts, roomId) => render(container, counts, roomId);

    document.querySelectorAll('[data-countdown]').forEach(box => {
        const label = box.querySelector('[data-countdown-label]');
        const deadline = new Date(box.dataset.countdown).getTime();
        if (!label || Number.isNaN(deadline)) return;
        const tick = () => {
            const remaining = Math.max(0, Math.floor((deadline - Date.now()) / 1000));
            label.textContent = remaining === 0 ? 'Đã hết hạn' :
                `${String(Math.floor(remaining / 60)).padStart(2, '0')}:${String(remaining % 60).padStart(2, '0')}`;
            if (remaining === 0) {
                const submit = box.closest('form')?.querySelector('button[type="submit"]');
                if (submit) submit.disabled = true;
            }
            if (remaining > 0) window.setTimeout(tick, 1000);
        };
        tick();
    });

    document.querySelectorAll('.guest-counts').forEach(counts => {
        const roomId = counts.dataset.roomId;
        const container = document.querySelector(`.guest-occupants[data-room-id="${CSS.escape(roomId)}"]`);
        if (!container) return;
        const inputs = [
            counts.querySelector(`[name="soNguoiLon_${CSS.escape(roomId)}"]`),
            counts.querySelector(`[name="soTreEmDuoi6_${CSS.escape(roomId)}"]`),
            counts.querySelector(`[name="soTreEmTu6Tuoi_${CSS.escape(roomId)}"]`)
        ];
        const update = () => {
            const values = inputs.map((input, i) => input
                ? Math.max(i === 0 ? 1 : 0, Math.min(20, parseInt(input.value || (i === 0 ? '1' : '0'), 10) || 0))
                : 0);
            render(container, values, roomId);
        };
        inputs.filter(Boolean).forEach(input => ['input', 'change'].forEach(event => input.addEventListener(event, update)));
        update();
    });
})();
