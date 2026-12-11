(() => {
    const digitsOnly = value => String(value || '').replace(/\D+/g, '');
    const formatDots = digits => digits.replace(/\B(?=(\d{3})+(?!\d))/g, '.');

    window.initMoneyInputs = function (root = document) {
        root.querySelectorAll('input[data-money-input]').forEach(input => {
            if (input.dataset.moneyBound === 'true') return;
            input.dataset.moneyBound = 'true';

            const validate = () => {
                const raw = digitsOnly(input.value);
                if (!raw) {
                    input.setCustomValidity('');
                    return;
                }
                const num = Number(raw);
                if (!Number.isFinite(num) || num < 1000 || num % 1000 !== 0) {
                    input.setCustomValidity('Số tiền phải lớn hơn 0 và chia hết cho 1.000 ₫.');
                } else {
                    input.setCustomValidity('');
                }
            };

            input.addEventListener('input', () => {
                const raw = digitsOnly(input.value);
                input.value = raw ? formatDots(raw.replace(/^0+(?=\d)/, '')) : '';
                validate();
            });

            if (input.value) {
                const raw = digitsOnly(input.value);
                input.value = raw ? formatDots(raw.replace(/^0+(?=\d)/, '')) : '';
            }
            validate();

            const form = input.form;
            if (form && form.dataset.moneySubmitBound !== 'true') {
                form.dataset.moneySubmitBound = 'true';
                form.addEventListener('submit', () => {
                    form.querySelectorAll('input[data-money-input]').forEach(el => {
                        el.value = digitsOnly(el.value);
                    });
                });
            }
        });
    };

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', () => window.initMoneyInputs());
    } else {
        window.initMoneyInputs();
    }
})();
