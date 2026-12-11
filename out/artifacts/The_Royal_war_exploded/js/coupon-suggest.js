(() => {
    const formatVnd = amount => Math.round(Number(amount) || 0).toLocaleString('vi-VN') + ' ₫';

    function calculateCouponDiscount(option, subtotal) {
        if (!option || !option.value || subtotal <= 0) return 0;
        const type = (option.dataset.type || '').trim().toUpperCase();
        const value = Number(option.dataset.value || 0);
        const max = Number(option.dataset.max || 0);
        let discount = (type === 'PHAN_TRAM' || type === 'PHẦN TRĂM')
            ? Math.round(subtotal * value / 100)
            : Math.round(value);
        if (max > 0) discount = Math.min(discount, max);
        return Math.max(0, Math.min(subtotal, discount));
    }

    function parseEligibleSet(raw) {
        if (raw == null) return null;
        return new Set(String(raw).split('|').filter(Boolean));
    }

    window.initServiceCouponSuggester = function ({ selectEl, hintEl, getContext }) {
        if (!selectEl) return null;
        const defaultOption = selectEl.querySelector('option[value=""]');
        const couponOptions = [...selectEl.querySelectorAll('option')].filter(opt => opt.value);
        couponOptions.forEach(opt => {
            if (!opt.dataset.baseLabel) opt.dataset.baseLabel = opt.textContent.trim();
        });

        const refresh = () => {
            const ctx = getContext ? (getContext() || {}) : {};
            const subtotal = Math.max(0, Number(ctx.subtotal || 0));
            const tierPercent = Math.max(0, Number(ctx.tierPercent || 0));
            const baseOrderTotal = ctx.baseOrderTotal == null || ctx.baseOrderTotal === ''
                ? null : Number(ctx.baseOrderTotal);
            const eligibleCodes = ctx.eligibleCodes instanceof Set
                ? ctx.eligibleCodes : parseEligibleSet(ctx.eligibleCodes);
            const tierDiscount = Math.round(subtotal * tierPercent / 100);
            const currentValue = selectEl.value;

            const ranked = couponOptions.map((opt, originalIndex) => {
                const minOrder = Number(opt.dataset.minOrder || 0);
                const couponDiscount = calculateCouponDiscount(opt, subtotal);
                const customerOk = eligibleCodes == null || eligibleCodes.has(opt.value);
                const orderOk = baseOrderTotal == null || (baseOrderTotal + subtotal) >= minOrder;
                const beatsTier = subtotal > 0 && customerOk && orderOk && couponDiscount > tierDiscount;
                return {
                    opt,
                    originalIndex,
                    couponDiscount,
                    customerOk,
                    orderOk,
                    minOrder,
                    beatsTier
                };
            });

            ranked.sort((a, b) => {
                if (a.beatsTier !== b.beatsTier) return a.beatsTier ? -1 : 1;
                if (a.customerOk !== b.customerOk) return a.customerOk ? -1 : 1;
                if (a.orderOk !== b.orderOk) return a.orderOk ? -1 : 1;
                if (b.couponDiscount !== a.couponDiscount) return b.couponDiscount - a.couponDiscount;
                return a.originalIndex - b.originalIndex;
            });

            const best = ranked.find(item => item.beatsTier) || null;
            if (defaultOption) selectEl.appendChild(defaultOption);
            ranked.forEach(item => {
                const { opt, couponDiscount, customerOk, orderOk, minOrder } = item;
                if (best && item === best) {
                    opt.textContent = '★ Gợi ý tốt nhất · ' + opt.dataset.baseLabel + ' (giảm ' + formatVnd(couponDiscount) + ')';
                } else if (!customerOk) {
                    opt.textContent = opt.dataset.baseLabel + ' (Không áp dụng cho khách này)';
                } else if (!orderOk) {
                    opt.textContent = opt.dataset.baseLabel + ' (Chưa đạt đơn tối thiểu ' + formatVnd(minOrder) + ')';
                } else if (subtotal > 0 && couponDiscount <= tierDiscount) {
                    opt.textContent = opt.dataset.baseLabel + ' (Ưu đãi hạng lợi hơn)';
                } else {
                    opt.textContent = opt.dataset.baseLabel + (couponDiscount > 0 ? ' (giảm ' + formatVnd(couponDiscount) + ')' : '');
                }
                selectEl.appendChild(opt);
            });
            selectEl.value = currentValue;

            if (!hintEl) return;
            hintEl.replaceChildren();
            if (subtotal <= 0) {
                hintEl.textContent = 'Chọn dịch vụ để hệ thống gợi ý mã giảm giá tốt nhất.';
                return;
            }
            if (best) {
                const text = document.createElement('span');
                text.textContent = 'Gợi ý tốt nhất: ' + best.opt.value + ' (giảm ' + formatVnd(best.couponDiscount) + ') ';
                hintEl.appendChild(text);
                if (selectEl.value !== best.opt.value) {
                    const btn = document.createElement('button');
                    btn.type = 'button';
                    btn.className = 'btn btn-sm btn-link p-0 align-baseline fw-semibold text-success';
                    btn.style.fontSize = 'inherit';
                    btn.textContent = 'Chọn mã này';
                    btn.addEventListener('click', () => {
                        selectEl.value = best.opt.value;
                        refresh();
                    });
                    hintEl.appendChild(btn);
                } else {
                    const chosen = document.createElement('span');
                    chosen.className = 'text-success fw-semibold';
                    chosen.textContent = '· Đang chọn';
                    hintEl.appendChild(chosen);
                }
            } else if (tierDiscount > 0) {
                hintEl.textContent = 'Ưu đãi hạng thành viên (' + tierPercent + '% · giảm ' + formatVnd(tierDiscount) + ') đang có lợi hơn hoặc bằng các mã dịch vụ hiện có.';
            } else {
                hintEl.textContent = couponOptions.length > 0
                    ? 'Chưa có mã giảm giá dịch vụ đạt điều kiện cho lượt này.'
                    : 'Hiện chưa có mã giảm giá dịch vụ khả dụng.';
            }
        };

        selectEl.addEventListener('change', refresh);
        refresh();
        return refresh;
    };
})();
