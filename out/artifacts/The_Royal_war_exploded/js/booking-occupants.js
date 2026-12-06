(function () {
    const text = (value) => String(value || '').replace(/[&<>"']/g, ch => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    }[ch]));

    function render(container, counts, roomId) {
        const [adults, under6, sixTo11] = counts;
        const total = adults + under6 + sixTo11;
        const previous = {};
        container.querySelectorAll('[data-guest-index][data-guest-field]').forEach(input => {
            previous[`${input.dataset.guestIndex}:${input.dataset.guestField}`] = input.value;
        });
        const dateMax = new Date().toISOString().slice(0, 10);
        let html = `<div class="occupants-heading"><strong>Khai báo ${total} khách lưu trú</strong><small>Thông tin này cần hoàn tất trước khi tạo đơn.</small></div><div class="occupants-grid">`;
        for (let i = 0; i < total; i++) {
            const isAdult = i < adults;
            const isUnder6 = i >= adults && i < adults + under6;
            const label = isAdult ? `Người lớn (từ 12 tuổi) ${i + 1}`
                : isUnder6 ? `Trẻ dưới 6 tuổi ${i - adults + 1}`
                : `Trẻ 6–11 tuổi ${i - adults - under6 + 1}`;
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

    document.querySelectorAll('.guest-counts,[data-guest-counts]').forEach(counts => {
        const roomId = counts.dataset.roomId;
        const container = document.querySelector(`.guest-occupants[data-room-id="${CSS.escape(roomId)}"]`);
        if (!container) return;
        const inputs = [
            counts.querySelector(`[name="soNguoiLon_${CSS.escape(roomId)}"]`),
            counts.querySelector(`[name="soTreEmDuoi6_${CSS.escape(roomId)}"]`),
            counts.querySelector(`[name="soTreEmTu6Tuoi_${CSS.escape(roomId)}"]`)
        ];
        const configuredCapacity = parseInt(counts.dataset.capacity || '4', 10) || 4;
        const capacity = Math.max(1, Math.min(4, configuredCapacity));
        const update = () => {
            const values = inputs.map((input, i) => input
                ? Math.max(i === 0 ? 1 : 0, Math.min(i === 0 ? capacity : 2, parseInt(input.value || (i === 0 ? '1' : '0'), 10) || 0))
                : 0);
            if (values[1] + values[2] > 2) {
                const changed = document.activeElement === inputs[1] ? 1 : 2;
                values[changed] = Math.max(0, 2 - values[changed === 1 ? 2 : 1]);
            }
            inputs.forEach((input, i) => { if (input) input.value = values[i]; });
            const total = values[0] + values[1] + values[2];
            const withinLimit = values[0] <= capacity && total <= capacity + 2;
            const existingNote = container.querySelector('.occupancy-summary');
            if (existingNote) existingNote.remove();
            render(container, values, roomId);
            const summary = document.createElement('div');
            summary.className = `occupancy-summary${withinLimit ? '' : ' is-invalid'}`;
            summary.textContent = 'Tổng ' + total + ' khách · tối đa ' + capacity + ' người từ 12 tuổi và 2 trẻ dưới 12 tuổi' + (withinLimit ? '' : ' — vui lòng giảm số khách.');
            container.prepend(summary);
            inputs.forEach(input => input?.setCustomValidity(withinLimit ? '' : `Tối đa ${capacity} người lớn và 2 trẻ bổ sung cho phòng này.`));
        };
        inputs.filter(Boolean).forEach(input => ['input', 'change'].forEach(event => input.addEventListener(event, update)));
        update();
    });

    document.querySelectorAll('form').forEach(form => form.addEventListener('submit', event => {
        const checkIn = form.querySelector('[name="nhanPhong"]')?.value;
        if (!checkIn) return;
        const [checkYear, checkMonth, checkDay] = checkIn.split('-').map(Number);
        for (const counts of form.querySelectorAll('.guest-counts,[data-guest-counts]')) {
            const roomId = counts.dataset.roomId;
            const adults = parseInt(counts.querySelector(`[name="soNguoiLon_${CSS.escape(roomId)}"], [name="nguoiLon"]`)?.value || '1', 10);
            const under6 = parseInt(counts.querySelector(`[name="soTreEmDuoi6_${CSS.escape(roomId)}"], [name="treEm"]`)?.value || '0', 10);
            const sixTo11 = parseInt(counts.querySelector(`[name="soTreEmTu6Tuoi_${CSS.escape(roomId)}"], [name="treEm6_11"]`)?.value || '0', 10);
            const container = form.querySelector(`.guest-occupants[data-room-id="${CSS.escape(roomId)}"]`) || form.querySelector('#drawerOccupants');
            if (!container) continue;
            for (const input of container.querySelectorAll('[data-guest-field="ngaySinh"]')) {
                input.setCustomValidity('');
                if (!input.value) continue;
                const index = Number(input.dataset.guestIndex);
                const [year, month, day] = input.value.split('-').map(Number);
                const age = checkYear - year - ((checkMonth < month || (checkMonth === month && checkDay < day)) ? 1 : 0);
                const expected = index < adults ? age >= 12
                    : index < adults + under6 ? age < 6
                    : index < adults + under6 + sixTo11 && age >= 6 && age < 12;
                if (age < 0 || !expected) {
                    input.setCustomValidity('Ngày sinh chưa khớp nhóm tuổi. Khách từ 12 tuổi kê khai là người lớn; trẻ dưới 6 và trẻ 6–11 tuổi chọn đúng nhóm.');
                    input.reportValidity();
                    event.preventDefault();
                    return;
                }
            }
        }
    }));

    const quickBookingForm = document.querySelector('#bookingFormSection form');
    if (quickBookingForm) quickBookingForm.addEventListener('submit', event => {
        const adults = Number(quickBookingForm.querySelector('[name="nguoiLon"]')?.value || 1);
        const under6 = Number(quickBookingForm.querySelector('[name="treEm"]')?.value || 0);
        const sixTo11 = Number(quickBookingForm.querySelector('[name="treEm6_11"]')?.value || 0);
        if (under6 + sixTo11 > 2) {
            event.preventDefault();
            window.alert('Mỗi phòng nhận tối đa 2 trẻ dưới 12 tuổi.');
            return;
        }
        const checkIn = quickBookingForm.querySelector('[name="nhanPhong"]')?.value;
        if (!checkIn) return;
        const [cy, cm, cd] = checkIn.split('-').map(Number);
        for (const input of quickBookingForm.querySelectorAll('#drawerOccupants [data-guest-field="ngaySinh"]')) {
            const [y, m, d] = (input.value || '').split('-').map(Number);
            const age = cy - y - ((cm < m || (cm === m && cd < d)) ? 1 : 0);
            const index = Number(input.dataset.guestIndex);
            const valid = index < adults ? age >= 12
                : index < adults + under6 ? age < 6
                : index < adults + under6 + sixTo11 && age >= 6 && age < 12;
            input.setCustomValidity('');
            if (!Number.isFinite(age) || age < 0 || !valid) {
                input.setCustomValidity('Ngày sinh chưa khớp nhóm tuổi. Khách từ 12 tuổi kê khai là người lớn; trẻ dưới 6 và trẻ 6–11 tuổi chọn đúng nhóm.');
                input.reportValidity();
                event.preventDefault();
                return;
            }
        }
    });
})();
