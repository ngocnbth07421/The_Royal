(function () {
    const root = document.getElementById('roomBookingCalendar');
    if (!root) return;

    const board = document.getElementById('roomCalendarBoard');
    const periodLabel = document.getElementById('roomCalendarPeriod');
    const clockLabel = document.getElementById('roomCalendarClock');
    const reservations = Array.from(root.querySelectorAll('.room-calendar-source')).map((source) => ({
        code: source.dataset.code || '—',
        customer: source.dataset.customer || 'Khách chưa xác định',
        start: parseDate(source.dataset.start),
        end: parseDate(source.dataset.end),
        status: source.dataset.status || 'Không rõ',
        total: Number(source.dataset.total) || 0
    })).filter((event) => event.start && event.end && event.end > event.start);

    const now = new Date();
    let selectedDate = new Date(now.getFullYear(), now.getMonth(), now.getDate());
    if (reservations.length && !reservations.some((event) => overlaps(event, dayStart(now), dayEnd(now)))) {
        const nearestReservation = reservations.reduce((nearest, event) =>
            Math.abs(event.start.getTime() - now.getTime()) < Math.abs(nearest.start.getTime() - now.getTime()) ? event : nearest
        );
        selectedDate = dayStart(nearestReservation.start);
    }
    let view = 'week';

    const statusStyles = [
        { match: ['tạm giữ', 'tam giu', 'hold'], color: '#9333ea' },
        { match: ['đã xác nhận', 'da xac nhan', 'confirmed'], color: '#2563eb' },
        { match: ['khách đang ở', 'khach dang o', 'đang ở', 'dang o', 'checked in'], color: '#0f766e' },
        { match: ['đã trả phòng', 'da tra phong', 'checked out'], color: '#64748b' },
        { match: ['không đến', 'khong den', 'no show'], color: '#f97316' },
        { match: ['đã hủy', 'da huy', 'không thành công', 'khong thanh cong', 'cancel', 'failed'], color: '#dc2626' }
    ];

    function parseDate(value) {
        if (!value) return null;
        const date = new Date(value);
        return Number.isNaN(date.getTime()) ? null : date;
    }
    function statusColor(status) {
        const normalized = String(status).toLocaleLowerCase('vi');
        const entry = statusStyles.find((style) => style.match.some((match) => normalized.includes(match)));
        return entry ? entry.color : '#557c56';
    }
    function dayStart(date) { return new Date(date.getFullYear(), date.getMonth(), date.getDate()); }
    function dayEnd(date) { const result = dayStart(date); result.setDate(result.getDate() + 1); return result; }
    function overlaps(event, start, end) { return event.start < end && event.end > start; }
    function escapeHtml(value) {
        return String(value).replace(/[&<>"']/g, (char) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[char]);
    }
    function formatDate(date, options) { return new Intl.DateTimeFormat('vi-VN', options).format(date); }
    function tooltip(event) {
        return [
            `Mã đặt phòng: ${event.code}`,
            `Khách hàng: ${event.customer}`,
            `Nhận phòng: ${formatDate(event.start, { dateStyle: 'short', timeStyle: 'short' })}`,
            `Trả phòng: ${formatDate(event.end, { dateStyle: 'short', timeStyle: 'short' })}`,
            `Trạng thái: ${event.status}`
        ].join('\n');
    }
    function weekStart(date) {
        const start = dayStart(date);
        start.setDate(start.getDate() - start.getDay());
        return start;
    }
    function updatePeriod() {
        if (view === 'year') periodLabel.textContent = String(selectedDate.getFullYear());
        else if (view === 'month') periodLabel.textContent = formatDate(selectedDate, { month: 'long', year: '2-digit' });
        else if (view === 'week') {
            const start = weekStart(selectedDate);
            const end = new Date(start); end.setDate(end.getDate() + 6);
            periodLabel.textContent = `${formatDate(start, { day: 'numeric', month: 'short' })} – ${formatDate(end, { day: 'numeric', month: 'short', year: '2-digit' })}`;
        } else periodLabel.textContent = formatDate(selectedDate, { day: 'numeric', month: 'long', year: '2-digit' });
    }
    function updateClock() {
        if (!clockLabel) return;
        clockLabel.textContent = `Giờ hiện tại: ${formatDate(new Date(), { hour: '2-digit', minute: '2-digit', hour12: false })} · GMT+7`;
    }
    function renderSchedule(dayCount) {
        const firstDay = view === 'week' ? weekStart(selectedDate) : dayStart(selectedDate);
        const today = dayStart(new Date());
        let html = `<div class="room-calendar-schedule-scroll"><div class="room-calendar-schedule" style="--calendar-day-count:${dayCount}">`;
        html += '<div class="room-calendar-corner">GMT+7</div>';
        const dates = [];
        for (let index = 0; index < dayCount; index++) {
            const date = new Date(firstDay); date.setDate(firstDay.getDate() + index); dates.push(date);
            const isToday = date.getTime() === today.getTime();
            const weekday = formatDate(date, { weekday: 'short' }).replace('.', '').toLocaleUpperCase('vi');
            html += `<div class="room-calendar-day-heading${isToday ? ' is-today' : ''}"><span>${escapeHtml(weekday)}</span><strong>${date.getDate()}</strong></div>`;
        }
        html += '<div class="room-calendar-hour-labels">';
        for (let hour = 0; hour < 24; hour++) html += `<div class="room-calendar-hour-label">${String(hour).padStart(2, '0')}:00</div>`;
        html += '</div>';
        dates.forEach((date) => {
            const start = dayStart(date), end = dayEnd(date);
            html += '<div class="room-calendar-day-column">';
            reservations.filter((event) => overlaps(event, start, end)).forEach((event) => {
                const visibleStart = Math.max(event.start.getTime(), start.getTime());
                const visibleEnd = Math.min(event.end.getTime(), end.getTime());
                const startMinutes = (visibleStart - start.getTime()) / 60000;
                const durationMinutes = (visibleEnd - visibleStart) / 60000;
                const top = startMinutes * 0.8 + 2;
                const height = Math.max(25, durationMinutes * 0.8 - 4);
                const timeText = `${formatDate(event.start, { hour: '2-digit', minute: '2-digit', hour12: false })} – ${formatDate(event.end, { hour: '2-digit', minute: '2-digit', hour12: false })}`;
                html += `<div class="room-calendar-timeline-event" title="${escapeHtml(tooltip(event))}" style="top:${top}px;height:${height}px;background:${statusColor(event.status)}"><span>${escapeHtml(event.code)}</span><small>${escapeHtml(event.customer)} · ${escapeHtml(timeText)}</small></div>`;
            });
            if (date.getTime() === today.getTime()) {
                const now = new Date();
                const minutes = now.getHours() * 60 + now.getMinutes();
                html += `<div class="room-calendar-now-line" style="top:${minutes * 0.8}px" aria-hidden="true"></div>`;
            }
            html += '</div>';
        });
        html += '</div></div>';
        board.innerHTML = html;
    }
    function eventPill(event) {
        return `<div class="room-calendar-event" title="${escapeHtml(tooltip(event))}" style="background:${statusColor(event.status)}">${escapeHtml(event.code)}</div>`;
    }
    function renderMonth() {
        const first = new Date(selectedDate.getFullYear(), selectedDate.getMonth(), 1);
        const gridStart = new Date(first); gridStart.setDate(first.getDate() - first.getDay());
        const headings = ['CN', 'Thứ 2', 'Thứ 3', 'Thứ 4', 'Thứ 5', 'Thứ 6', 'Thứ 7'];
        let html = '<div class="room-calendar-month">';
        headings.forEach((name) => { html += `<div class="room-calendar-weekday">${name}</div>`; });
        for (let index = 0; index < 42; index++) {
            const date = new Date(gridStart); date.setDate(gridStart.getDate() + index);
            const events = reservations.filter((event) => overlaps(event, dayStart(date), dayEnd(date)));
            html += `<div class="room-calendar-day${date.getMonth() !== selectedDate.getMonth() ? ' other-month' : ''}"><div class="room-calendar-day-number">${date.getDate()}</div>`;
            events.slice(0, 3).forEach((event) => { html += eventPill(event); });
            if (events.length > 3) html += `<div class="room-calendar-more">+${events.length - 3} đơn khác</div>`;
            html += '</div>';
        }
        board.innerHTML = `${html}</div>`;
    }
    function renderYear() {
        const year = selectedDate.getFullYear();
        const names = ['CN', 'T2', 'T3', 'T4', 'T5', 'T6', 'T7'];
        let html = '<div class="room-calendar-year">';
        for (let month = 0; month < 12; month++) {
            const first = new Date(year, month, 1), count = new Date(year, month + 1, 0).getDate();
            const offset = first.getDay();
            html += `<section class="room-calendar-year-month"><h4>${formatDate(first, { month: 'long' })}</h4><div class="room-calendar-mini-grid">`;
            names.forEach((name) => { html += `<b>${name}</b>`; });
            for (let blank = 0; blank < offset; blank++) html += '<span></span>';
            for (let day = 1; day <= count; day++) {
                const date = new Date(year, month, day);
                const events = reservations.filter((event) => overlaps(event, dayStart(date), dayEnd(date)));
                const title = events.map(tooltip).join('\n\n');
                html += `<span class="room-calendar-mini-day${events.length ? ' has-event' : ''}"${title ? ` title="${escapeHtml(title)}"` : ''}>${day}</span>`;
            }
            html += '</div></section>';
        }
        board.innerHTML = `${html}</div>`;
    }
    function render() {
        updatePeriod(); updateClock();
        root.querySelectorAll('[data-calendar-view]').forEach((button) => button.classList.toggle('active', button.dataset.calendarView === view));
        if (!reservations.length) {
            board.innerHTML = '<div class="room-calendar-empty">Phòng chưa có lịch đặt phòng để hiển thị.</div>';
            return;
        }
        if (view === 'week') renderSchedule(7);
        else if (view === 'day') renderSchedule(1);
        else if (view === 'year') renderYear();
        else renderMonth();
    }
    root.querySelectorAll('[data-calendar-view]').forEach((button) => button.addEventListener('click', () => { view = button.dataset.calendarView; render(); }));
    root.querySelectorAll('[data-calendar-nav]').forEach((button) => button.addEventListener('click', () => {
        const action = button.dataset.calendarNav;
        if (action === 'today') selectedDate = dayStart(new Date());
        else {
            const amount = action === 'prev' ? -1 : 1;
            if (view === 'year') selectedDate.setFullYear(selectedDate.getFullYear() + amount);
            else if (view === 'month') { selectedDate.setDate(1); selectedDate.setMonth(selectedDate.getMonth() + amount); }
            else selectedDate.setDate(selectedDate.getDate() + amount * (view === 'week' ? 7 : 1));
        }
        render();
    }));
    render();
    window.setInterval(render, 60000);
})();
